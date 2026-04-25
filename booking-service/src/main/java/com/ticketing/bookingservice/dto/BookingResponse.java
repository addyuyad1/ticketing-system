package com.ticketing.bookingservice.dto;

import java.time.Instant;
import java.util.UUID;

public record BookingResponse(
        UUID bookingId,
        UUID userId,
        UUID eventId,
        int quantity,
        String status,
        String failureReason,
        Instant createdAt,
        Instant updatedAt
) {
}
