package com.ticketing.common.messaging;

import java.time.Instant;
import java.util.UUID;

public record BookingStatusMessage(
        UUID bookingId,
        UUID userId,
        UUID eventId,
        int quantity,
        String status,
        String reason,
        Instant occurredAt
) {
}
