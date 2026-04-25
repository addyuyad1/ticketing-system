package com.ticketing.eventservice.repository;

import com.ticketing.eventservice.entity.Seat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SeatRepository extends JpaRepository<Seat, UUID> {

    List<Seat> findByEventIdAndBookedFalseOrderBySeatNumberAsc(UUID eventId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Seat s where s.event.id = :eventId and s.seatNumber = :seatNumber")
    Optional<Seat> findForUpdate(@Param("eventId") UUID eventId, @Param("seatNumber") String seatNumber);
}
