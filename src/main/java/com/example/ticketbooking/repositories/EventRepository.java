package com.example.ticketbooking.repositories;

import com.example.ticketbooking.entities.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByTypeOrderByCreatedAtDesc(String type);
}
