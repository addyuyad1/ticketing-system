package com.ticketing.eventservice.dto;

import java.util.UUID;

public record InventoryAdjustmentResponse(
        UUID eventId,
        int availableSeats,
        int requestedSeats
) {
}
