package com.ticketing.notificationservice.service;

import java.time.Instant;
import java.util.UUID;

public record NotificationReceipt(
        UUID bookingId,
        Instant dispatchedAt,
        int channels
) {
}
