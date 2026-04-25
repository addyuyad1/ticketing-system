package com.ticketing.notificationservice.controller;

import com.ticketing.common.api.ApiResponse;
import com.ticketing.common.messaging.NotificationCommand;
import com.ticketing.notificationservice.service.NotificationReceipt;
import com.ticketing.notificationservice.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/booking-status")
    public ApiResponse<NotificationReceipt> bookingStatus(@Valid @RequestBody NotificationCommand command) {
        return ApiResponse.success(notificationService.dispatch(command));
    }
}
