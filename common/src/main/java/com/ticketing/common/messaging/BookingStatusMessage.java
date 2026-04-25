package com.ticketing.common.messaging;

import java.time.Instant;
import java.util.UUID;

public record BookingStatusMessage(
        UUID bookingId,
        UUID userId,
        UUID eventId,
        UUID seatId,
        String seatNumber,
        String status,
        String reason,
        Instant occurredAt
) {
}
