package com.ticketing.eventservice.service;

import com.ticketing.common.exceptions.ResourceNotFoundException;
import com.ticketing.eventservice.dto.AvailableSeatResponse;
import com.ticketing.eventservice.dto.CreateEventRequest;
import com.ticketing.eventservice.dto.EventResponse;
import com.ticketing.eventservice.entity.Event;
import com.ticketing.eventservice.entity.Seat;
import com.ticketing.eventservice.repository.EventRepository;
import com.ticketing.eventservice.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    @Transactional
    public EventResponse create(CreateEventRequest request) {
        Event event = new Event();
        event.setName(request.name());
        event.setVenue(request.venue());
        event.setStartsAt(request.startsAt());
        event.setTotalSeats(request.totalSeats());
        event.setAvailableSeats(request.totalSeats());
        Event savedEvent = eventRepository.save(event);

        List<Seat> seats = new ArrayList<>(request.totalSeats());
        for (int i = 1; i <= request.totalSeats(); i++) {
            Seat seat = new Seat();
            seat.setEvent(savedEvent);
            seat.setSeatNumber("S-" + i);
            seat.setBooked(false);
            seats.add(seat);
        }
        seatRepository.saveAll(seats);
        return toResponse(savedEvent);
    }

    @Transactional(readOnly = true)
    public EventResponse get(UUID eventId) {
        return eventRepository.findById(eventId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("EVENT_NOT_FOUND", "Event not found for id " + eventId));
    }

    @Transactional(readOnly = true)
    public List<EventResponse> list() {
        return eventRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AvailableSeatResponse> getAvailableSeats(UUID eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("EVENT_NOT_FOUND", "Event not found for id " + eventId);
        }

        return seatRepository.findByEventIdAndBookedFalseOrderBySeatNumberAsc(eventId)
                .stream()
                .map(seat -> new AvailableSeatResponse(seat.getId(), seat.getSeatNumber()))
                .toList();
    }

    EventResponse toResponse(Event event) {
        return new EventResponse(
                event.getId(),
                event.getName(),
                event.getVenue(),
                event.getStartsAt(),
                event.getTotalSeats(),
                event.getAvailableSeats(),
                event.getVersion()
        );
    }
}
