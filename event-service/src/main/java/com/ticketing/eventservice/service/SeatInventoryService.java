package com.ticketing.eventservice.service;

import com.ticketing.common.exceptions.ConflictException;
import com.ticketing.common.exceptions.ResourceNotFoundException;
import com.ticketing.common.messaging.InventoryReservationCommand;
import com.ticketing.common.messaging.SeatReservationResult;
import com.ticketing.eventservice.entity.Event;
import com.ticketing.eventservice.entity.Seat;
import com.ticketing.eventservice.repository.EventRepository;
import com.ticketing.eventservice.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SeatInventoryService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    @Transactional
    public SeatReservationResult reserve(UUID eventId, UUID seatId, InventoryReservationCommand command) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("EVENT_NOT_FOUND", "Event not found for id " + eventId));

        Seat seat = seatRepository.findForUpdate(eventId, seatId)
                .orElseThrow(() -> new ResourceNotFoundException("SEAT_NOT_FOUND", "Seat not found for event and seat id"));

        if (seat.isBooked()) {
            if (command.bookingId().equals(seat.getBookingId())) {
                return new SeatReservationResult(event.getId(), seat.getId(), seat.getSeatNumber(), event.getAvailableSeats());
            }
            throw new ConflictException("SEAT_ALREADY_BOOKED", "Seat " + seat.getSeatNumber() + " is already booked");
        }

        seat.setBooked(true);
        seat.setBookingId(command.bookingId());
        seat.setBookedByUserId(command.userId());
        seat.setBookedAt(Instant.now());
        event.setAvailableSeats(Math.max(event.getAvailableSeats() - 1, 0));

        seatRepository.save(seat);
        eventRepository.save(event);

        return new SeatReservationResult(event.getId(), seat.getId(), seat.getSeatNumber(), event.getAvailableSeats());
    }
}
