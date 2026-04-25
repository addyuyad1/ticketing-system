package com.ticketing.queueservice.service;

import com.ticketing.common.messaging.BookingStatusMessage;
import com.ticketing.common.messaging.NotificationCommand;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class NotificationRelayService {

    private final RestClient restClient;

    public NotificationRelayService(RestClient notificationServiceRestClient) {
        this.restClient = notificationServiceRestClient;
    }

    public void relay(BookingStatusMessage message) {
        String statusText = "CONFIRMED".equals(message.status()) ? "confirmed" : "rejected";
        String subject = "Booking " + statusText;
        String body = "Booking %s for event %s was %s. Quantity: %d. Reason: %s"
                .formatted(message.bookingId(), message.eventId(), statusText, message.quantity(), message.reason());

        restClient.post()
                .uri("/internal/notifications/booking-status")
                .body(new NotificationCommand(
                        message.bookingId(),
                        message.userId(),
                        subject,
                        body
                ))
                .retrieve()
                .toBodilessEntity();
    }
}
