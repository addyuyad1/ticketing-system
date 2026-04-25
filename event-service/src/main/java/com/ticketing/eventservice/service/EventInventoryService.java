package com.ticketing.eventservice.service;

import com.ticketing.common.exceptions.ConflictException;
import com.ticketing.common.exceptions.ResourceNotFoundException;
import com.ticketing.common.messaging.InventoryReservationCommand;
import com.ticketing.eventservice.dto.InventoryAdjustmentResponse;
import com.ticketing.eventservice.entity.Event;
import com.ticketing.eventservice.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventInventoryService {

    private final EventRepository eventRepository;

    @Retryable(
            retryFor = OptimisticLockingFailureException.class,
            maxAttempts = 4,
            backoff = @Backoff(delay = 25, multiplier = 2.0)
    )
    @Transactional
    public InventoryAdjustmentResponse reserve(UUID eventId, InventoryReservationCommand command) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("EVENT_NOT_FOUND", "Event not found for id " + eventId));

        if (event.getAvailableSeats() < command.quantity()) {
            throw new ConflictException("INSUFFICIENT_INVENTORY", "Not enough seats available");
        }

        event.setAvailableSeats(event.getAvailableSeats() - command.quantity());
        Event saved = eventRepository.saveAndFlush(event);
        return new InventoryAdjustmentResponse(saved.getId(), saved.getAvailableSeats(), command.quantity());
    }

    @Retryable(
            retryFor = OptimisticLockingFailureException.class,
            maxAttempts = 4,
            backoff = @Backoff(delay = 25, multiplier = 2.0)
    )
    @Transactional
    public InventoryAdjustmentResponse release(UUID eventId, InventoryReservationCommand command) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("EVENT_NOT_FOUND", "Event not found for id " + eventId));

        int replenished = Math.min(event.getAvailableSeats() + command.quantity(), event.getTotalSeats());
        event.setAvailableSeats(replenished);
        Event saved = eventRepository.saveAndFlush(event);
        return new InventoryAdjustmentResponse(saved.getId(), saved.getAvailableSeats(), command.quantity());
    }
}
