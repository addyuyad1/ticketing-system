package com.ticketing.eventservice.dto;

import java.util.UUID;

public record AvailableSeatResponse(
        UUID seatId,
        String seatNumber
) {
}
