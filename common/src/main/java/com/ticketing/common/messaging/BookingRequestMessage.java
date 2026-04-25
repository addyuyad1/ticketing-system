package com.ticketing.common.messaging;

import java.time.Instant;
import java.util.UUID;

public record BookingRequestMessage(
        UUID bookingId,
        UUID userId,
        UUID eventId,
        UUID seatId,
        String seatNumber,
        String lockToken,
        Instant requestedAt
) {
}
