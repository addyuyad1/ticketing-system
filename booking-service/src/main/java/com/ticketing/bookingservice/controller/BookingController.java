package com.ticketing.bookingservice.controller;

import com.ticketing.bookingservice.dto.BookingResponse;
import com.ticketing.bookingservice.dto.CreateBookingRequest;
import com.ticketing.bookingservice.service.BookingOrchestratorService;
import com.ticketing.bookingservice.service.BookingQueryService;
import com.ticketing.common.api.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingOrchestratorService bookingOrchestratorService;
    private final BookingQueryService bookingQueryService;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ApiResponse<BookingResponse> create(Authentication authentication, @Valid @RequestBody CreateBookingRequest request) {
        UUID userId = UUID.fromString(authentication.getName());
        return ApiResponse.success(bookingOrchestratorService.create(userId, request));
    }

    @GetMapping("/{bookingId}")
    public ApiResponse<BookingResponse> get(Authentication authentication, @PathVariable UUID bookingId) {
        UUID userId = UUID.fromString(authentication.getName());
        return ApiResponse.success(bookingQueryService.getForUser(bookingId, userId));
    }

    @GetMapping
    public ApiResponse<List<BookingResponse>> list(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        return ApiResponse.success(bookingQueryService.getByUser(userId));
    }
}
