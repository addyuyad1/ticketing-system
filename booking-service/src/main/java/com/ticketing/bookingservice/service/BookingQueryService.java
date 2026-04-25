package com.ticketing.bookingservice.service;

import com.ticketing.bookingservice.dto.BookingResponse;
import com.ticketing.bookingservice.entity.Booking;
import com.ticketing.bookingservice.repository.BookingRepository;
import com.ticketing.common.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingQueryService {

    private final BookingRepository bookingRepository;

    @Transactional(readOnly = true)
    public BookingResponse get(UUID bookingId) {
        return bookingRepository.findById(bookingId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("BOOKING_NOT_FOUND", "Booking not found for id " + bookingId));
    }

    @Transactional(readOnly = true)
    public BookingResponse getForUser(UUID bookingId, UUID userId) {
        return bookingRepository.findByIdAndUserId(bookingId, userId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("BOOKING_NOT_FOUND", "Booking not found for id " + bookingId));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getByUser(UUID userId) {
        return bookingRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getUserId(),
                booking.getEventId(),
                booking.getSeatId(),
                booking.getSeatNumber(),
                booking.getStatus().name(),
                booking.getFailureReason(),
                booking.getCreatedAt(),
                booking.getUpdatedAt()
        );
    }
}
