package com.ticketing.eventservice.dto;

import java.time.Instant;
import java.util.UUID;

public record EventResponse(
        UUID id,
        String name,
        String venue,
        Instant startsAt,
        int totalSeats,
        int availableSeats,
        long version
) {
}
