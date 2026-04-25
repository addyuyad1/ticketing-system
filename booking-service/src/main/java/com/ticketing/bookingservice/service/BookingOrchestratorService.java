package com.ticketing.bookingservice.service;

import com.ticketing.bookingservice.dto.BookingResponse;
import com.ticketing.bookingservice.dto.CreateBookingRequest;
import com.ticketing.bookingservice.entity.Booking;
import com.ticketing.bookingservice.entity.BookingStatus;
import com.ticketing.bookingservice.kafka.BookingRequestProducer;
import com.ticketing.bookingservice.kafka.BookingStatusPublisher;
import com.ticketing.bookingservice.redis.BookingRateLimitService;
import com.ticketing.bookingservice.redis.RedisLockService;
import com.ticketing.bookingservice.repository.BookingRepository;
import com.ticketing.common.constants.RedisKeys;
import com.ticketing.common.exceptions.BusinessException;
import com.ticketing.common.exceptions.ConflictException;
import com.ticketing.common.exceptions.ResourceNotFoundException;
import com.ticketing.common.messaging.BookingRequestMessage;
import com.ticketing.common.messaging.BookingStatusMessage;
import com.ticketing.common.messaging.InventoryReservationCommand;
import com.ticketing.common.messaging.SeatReservationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingOrchestratorService {

    private static final Duration LOCK_TTL = Duration.ofMinutes(5);

    private final BookingRepository bookingRepository;
    private final BookingQueryService bookingQueryService;
    private final EventInventoryClient eventInventoryClient;
    private final RedisLockService redisLockService;
    private final BookingRateLimitService bookingRateLimitService;
    private final BookingRequestProducer bookingRequestProducer;
    private final BookingStatusPublisher bookingStatusPublisher;
    private final Clock clock;

    public BookingResponse create(UUID userId, CreateBookingRequest request) {
        bookingRateLimitService.validate(userId);

        String lockKey = RedisKeys.SEAT_LOCK_PREFIX + request.seatId();
        String lockToken = UUID.randomUUID().toString();
        log.info("Received booking attempt user={} event={} seatId={} seatNumber={}",
                userId, request.eventId(), request.seatId(), request.seatNumber());

        if (!redisLockService.tryAcquire(lockKey, lockToken, LOCK_TTL)) {
            log.warn("Seat lock unavailable for seat {} requested by user {}", request.seatId(), userId);
            throw new ConflictException("SEAT_LOCKED", "Seat is currently being booked by another user");
        }

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setEventId(request.eventId());
        booking.setSeatId(request.seatId());
        booking.setSeatNumber(request.seatNumber());
        booking.setStatus(BookingStatus.PENDING);
        booking = bookingRepository.saveAndFlush(booking);

        try {
            bookingRequestProducer.publish(new BookingRequestMessage(
                    booking.getId(),
                    userId,
                    request.eventId(),
                    request.seatId(),
                    request.seatNumber(),
                    lockToken,
                    Instant.now(clock)
            ));
            log.info("Queued booking {} for asynchronous processing", booking.getId());
            return bookingQueryService.toResponse(booking);
        } catch (Exception exception) {
            log.error("Failed to enqueue booking {}", booking.getId(), exception);
            booking.setStatus(BookingStatus.REJECTED);
            booking.setFailureReason("Failed to queue booking request");
            Booking rejected = bookingRepository.saveAndFlush(booking);
            publishStatus(rejected, "Failed to queue booking request");
            redisLockService.release(lockKey, lockToken);
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "BOOKING_QUEUE_UNAVAILABLE",
                    "Booking queue is unavailable");
        }
    }

    @Transactional(noRollbackFor = BusinessException.class)
    public void processQueuedBooking(BookingRequestMessage message) {
        Booking booking = bookingRepository.findById(message.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("BOOKING_NOT_FOUND",
                        "Booking not found for id " + message.bookingId()));

        if (booking.getStatus() != BookingStatus.PENDING) {
            log.info("Skipping booking {} because status is {}", booking.getId(), booking.getStatus());
            return;
        }

        try {
            SeatReservationResult reservation = eventInventoryClient.reserve(
                    message.eventId(),
                    message.seatId(),
                    new InventoryReservationCommand(message.bookingId(), message.userId())
            );

            booking.setSeatId(reservation.seatId());
            booking.setSeatNumber(reservation.seatNumber());
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setFailureReason(null);
            Booking confirmed = bookingRepository.saveAndFlush(booking);
            publishStatus(confirmed, "Seat booked successfully");
            releaseSeatLock(message);
            log.info("Booking {} confirmed for seat {}", confirmed.getId(), confirmed.getSeatNumber());
        } catch (ConflictException | ResourceNotFoundException exception) {
            log.warn("Booking {} rejected: {}", message.bookingId(), exception.getMessage());
            rejectBooking(message, exception.getMessage());
        } catch (BusinessException exception) {
            if (exception.getStatus().is5xxServerError() || exception.getStatus().value() == 502) {
                log.warn("Transient booking failure for {} - will retry", message.bookingId(), exception);
                throw exception;
            }
            log.warn("Booking {} failed without retry: {}", message.bookingId(), exception.getMessage());
            rejectBooking(message, exception.getMessage());
        } catch (Exception exception) {
            log.error("Unexpected processing failure for booking {}", message.bookingId(), exception);
            throw exception;
        }
    }

    @Transactional(noRollbackFor = BusinessException.class)
    public void handleExhaustedRetries(BookingRequestMessage message, Exception exception) {
        log.error("Retries exhausted for booking {}", message.bookingId(), exception);
        rejectBooking(message, "Booking processing failed after retries");
    }

    private void rejectBooking(BookingRequestMessage message, String reason) {
        Booking booking = bookingRepository.findById(message.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("BOOKING_NOT_FOUND",
                        "Booking not found for id " + message.bookingId()));

        if (booking.getStatus() != BookingStatus.PENDING) {
            releaseSeatLock(message);
            return;
        }

        booking.setStatus(BookingStatus.REJECTED);
        booking.setFailureReason(reason);
        Booking rejected = bookingRepository.saveAndFlush(booking);
        publishStatus(rejected, reason);
        releaseSeatLock(message);
        log.warn("Booking {} marked rejected: {}", rejected.getId(), reason);
    }

    private void releaseSeatLock(BookingRequestMessage message) {
        redisLockService.release(RedisKeys.SEAT_LOCK_PREFIX + message.seatId(), message.lockToken());
    }

    private void publishStatus(Booking booking, String reason) {
        bookingStatusPublisher.publish(new BookingStatusMessage(
                booking.getId(),
                booking.getUserId(),
                booking.getEventId(),
                booking.getSeatId(),
                booking.getSeatNumber(),
                booking.getStatus().name(),
                reason,
                Instant.now(clock)
        ));
    }
}
