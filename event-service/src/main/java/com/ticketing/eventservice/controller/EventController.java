package com.ticketing.eventservice.controller;

import com.ticketing.common.api.ApiResponse;
import com.ticketing.eventservice.dto.AvailableSeatResponse;
import com.ticketing.eventservice.dto.CreateEventRequest;
import com.ticketing.eventservice.dto.EventResponse;
import com.ticketing.eventservice.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EventResponse> create(@Valid @RequestBody CreateEventRequest request) {
        return ApiResponse.success(eventService.create(request));
    }

    @GetMapping
    public ApiResponse<List<EventResponse>> list() {
        return ApiResponse.success(eventService.list());
    }

    @GetMapping("/{eventId}")
    public ApiResponse<EventResponse> get(@PathVariable UUID eventId) {
        return ApiResponse.success(eventService.get(eventId));
    }

    @GetMapping("/{eventId}/available-seats")
    public ApiResponse<List<AvailableSeatResponse>> getAvailableSeats(@PathVariable UUID eventId) {
        return ApiResponse.success(eventService.getAvailableSeats(eventId));
    }
}
