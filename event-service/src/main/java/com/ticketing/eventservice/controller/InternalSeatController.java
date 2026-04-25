package com.ticketing.eventservice.controller;

import com.ticketing.common.api.ApiResponse;
import com.ticketing.common.messaging.InventoryReservationCommand;
import com.ticketing.common.messaging.SeatReservationResult;
import com.ticketing.eventservice.service.SeatInventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/internal/events/{eventId}/seats")
@RequiredArgsConstructor
public class InternalSeatController {

    private final SeatInventoryService seatInventoryService;

    @PostMapping("/{seatNumber}/reserve")
    public ApiResponse<SeatReservationResult> reserve(
            @PathVariable UUID eventId,
            @PathVariable String seatNumber,
            @Valid @RequestBody InventoryReservationCommand request
    ) {
        return ApiResponse.success(seatInventoryService.reserve(eventId, seatNumber, request));
    }
}
