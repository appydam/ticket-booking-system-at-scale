package com.example.ticketbooking.repositories;

import com.example.ticketbooking.entities.Show;
import com.example.ticketbooking.entities.ShowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {

    @Query("SELECT s FROM Show s WHERE s.event.id = :eventId " +
            "AND s.startTime >= :startDate AND s.startTime < :endDate " +
            "AND s.status = :status ORDER BY s.startTime")
    List<Show> findByEventAndDateRange(
            @Param("eventId") Long eventId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") ShowStatus status);
}
