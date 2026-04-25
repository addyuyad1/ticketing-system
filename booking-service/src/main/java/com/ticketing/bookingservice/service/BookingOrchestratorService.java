package com.ticketing.bookingservice.service;

import com.ticketing.bookingservice.dto.BookingResponse;
import com.ticketing.bookingservice.dto.CreateBookingRequest;
import com.ticketing.bookingservice.entity.Booking;
import com.ticketing.bookingservice.entity.BookingStatus;
import com.ticketing.bookingservice.kafka.BookingStatusPublisher;
import com.ticketing.bookingservice.redis.RedisLockService;
import com.ticketing.bookingservice.repository.BookingRepository;
import com.ticketing.common.constants.RedisKeys;
import com.ticketing.common.exceptions.BusinessException;
import com.ticketing.common.exceptions.ConflictException;
import com.ticketing.common.messaging.BookingStatusMessage;
import com.ticketing.common.messaging.InventoryReservationCommand;
import com.ticketing.common.messaging.SeatReservationResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingOrchestratorService {

    private static final Duration LOCK_TTL = Duration.ofSeconds(5);

    private final BookingRepository bookingRepository;
    private final BookingQueryService bookingQueryService;
    private final EventInventoryClient eventInventoryClient;
    private final RedisLockService redisLockService;
    private final BookingStatusPublisher bookingStatusPublisher;
    private final Clock clock;

    @Transactional(noRollbackFor = BusinessException.class)
    public BookingResponse create(UUID userId, CreateBookingRequest request) {
        String lockKey = RedisKeys.BOOKING_IDEMPOTENCY_PREFIX + userId + ":" + request.eventId() + ":" + request.seatNumber();
        String lockValue = UUID.randomUUID().toString();

        if (!redisLockService.tryAcquire(lockKey, lockValue, LOCK_TTL)) {
            throw new ConflictException("BOOKING_IN_FLIGHT", "A booking request is already in progress for this seat");
        }

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setEventId(request.eventId());
        booking.setSeatNumber(request.seatNumber());
        booking.setStatus(BookingStatus.PENDING);
        booking = bookingRepository.saveAndFlush(booking);

        try {
            SeatReservationResult reservation = eventInventoryClient.reserve(
                    request.eventId(),
                    request.seatNumber(),
                    new InventoryReservationCommand(booking.getId(), userId)
            );

            booking.setSeatId(reservation.seatId());
            booking.setSeatNumber(reservation.seatNumber());
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setFailureReason(null);
            Booking saved = bookingRepository.saveAndFlush(booking);
            publish(saved, "Inventory reserved successfully");
            return bookingQueryService.toResponse(saved);
        } catch (BusinessException exception) {
            booking.setStatus(BookingStatus.REJECTED);
            booking.setFailureReason(exception.getMessage());
            Booking saved = bookingRepository.saveAndFlush(booking);
            publish(saved, exception.getMessage());
            throw exception;
        } catch (Exception exception) {
            booking.setStatus(BookingStatus.REJECTED);
            booking.setFailureReason(exception.getMessage());
            Booking saved = bookingRepository.saveAndFlush(booking);
            publish(saved, "Unexpected booking failure");
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "BOOKING_PROCESSING_ERROR",
                    "Booking could not be completed");
        } finally {
            redisLockService.release(lockKey, lockValue);
        }
    }

    private void publish(Booking booking, String reason) {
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
