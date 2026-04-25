package com.ticketing.bookingservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record CreateBookingRequest(
        @NotNull UUID eventId,
        @NotBlank String seatNumber
) {
}
