package com.ticketing.bookingservice.dto;

import java.time.Instant;
import java.util.UUID;

public record BookingResponse(
        UUID bookingId,
        UUID userId,
        UUID eventId,
        UUID seatId,
        String seatNumber,
        String status,
        String failureReason,
        Instant createdAt,
        Instant updatedAt
) {
}
