package com.ticketing.eventservice.controller;

import com.ticketing.common.api.ApiResponse;
import com.ticketing.common.messaging.InventoryReservationCommand;
import com.ticketing.eventservice.dto.InventoryAdjustmentResponse;
import com.ticketing.eventservice.service.EventInventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/internal/events/{eventId}/inventory")
@RequiredArgsConstructor
public class InternalInventoryController {

    private final EventInventoryService eventInventoryService;

    @PostMapping("/reserve")
    public ApiResponse<InventoryAdjustmentResponse> reserve(
            @PathVariable UUID eventId,
            @Valid @RequestBody InventoryReservationCommand request
    ) {
        return ApiResponse.success(eventInventoryService.reserve(eventId, request));
    }

    @PostMapping("/release")
    public ApiResponse<InventoryAdjustmentResponse> release(
            @PathVariable UUID eventId,
            @Valid @RequestBody InventoryReservationCommand request
    ) {
        return ApiResponse.success(eventInventoryService.release(eventId, request));
    }
}
