package com.ticketing.eventservice.repository;

import com.ticketing.eventservice.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {
}
