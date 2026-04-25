package com.ticketing.common.messaging;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record NotificationCommand(
        @NotNull UUID bookingId,
        @NotNull UUID userId,
        @NotBlank String subject,
        @NotBlank String message
) {
}
