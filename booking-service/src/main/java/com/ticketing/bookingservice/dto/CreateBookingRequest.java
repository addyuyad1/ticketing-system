package com.ticketing.bookingservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateBookingRequest(
        @NotNull UUID userId,
        @NotNull UUID eventId,
        @Min(1) int quantity
) {
}
