package com.ticketing.bookingservice.service;

import com.ticketing.common.exceptions.BusinessException;
import com.ticketing.common.exceptions.ConflictException;
import com.ticketing.common.messaging.InventoryReservationCommand;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Component
public class EventInventoryClient {

    private final RestClient restClient;

    public EventInventoryClient(RestClient eventServiceRestClient) {
        this.restClient = eventServiceRestClient;
    }

    public void reserve(UUID eventId, InventoryReservationCommand command) {
        try {
            restClient.post()
                    .uri("/internal/events/{eventId}/inventory/reserve", eventId)
                    .body(command)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        throw new ConflictException("INVENTORY_RESERVATION_FAILED", "Inventory reservation rejected");
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                        throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "EVENT_SERVICE_UNAVAILABLE",
                                "Event service is unavailable");
                    })
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "EVENT_SERVICE_ERROR",
                    "Failed to communicate with event service");
        }
    }
}
