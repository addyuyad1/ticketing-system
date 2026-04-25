package com.ticketing.common.messaging;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record InventoryReservationCommand(
        @NotNull UUID bookingId,
        @NotNull UUID userId
) {
}
