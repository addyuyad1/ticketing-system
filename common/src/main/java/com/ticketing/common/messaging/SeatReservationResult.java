package com.ticketing.common.messaging;

import java.util.UUID;

public record SeatReservationResult(
        UUID eventId,
        UUID seatId,
        String seatNumber,
        int remainingAvailableSeats
) {
}
