package com.ticketing.bookingservice.service;

import com.ticketing.common.api.ApiResponse;
import com.ticketing.common.exceptions.BusinessException;
import com.ticketing.common.exceptions.ConflictException;
import com.ticketing.common.messaging.InventoryReservationCommand;
import com.ticketing.common.messaging.SeatReservationResult;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Component
public class EventInventoryClient {

    private static final ParameterizedTypeReference<ApiResponse<SeatReservationResult>> RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient restClient;

    public EventInventoryClient(RestClient eventServiceRestClient) {
        this.restClient = eventServiceRestClient;
    }

    public SeatReservationResult reserve(UUID eventId, String seatNumber, InventoryReservationCommand command) {
        try {
            ApiResponse<SeatReservationResult> response = restClient.post()
                    .uri("/internal/events/{eventId}/seats/{seatNumber}/reserve", eventId, seatNumber)
                    .body(command)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        throw new ConflictException("SEAT_RESERVATION_FAILED", "Seat reservation rejected");
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                        throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "EVENT_SERVICE_UNAVAILABLE",
                                "Event service is unavailable");
                    })
                    .body(RESPONSE_TYPE);

            if (response == null || response.data() == null) {
                throw new BusinessException(HttpStatus.BAD_GATEWAY, "EVENT_SERVICE_EMPTY_RESPONSE",
                        "Event service returned an empty response");
            }

            return response.data();
        } catch (RestClientException exception) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "EVENT_SERVICE_ERROR",
                    "Failed to communicate with event service");
        }
    }
}
