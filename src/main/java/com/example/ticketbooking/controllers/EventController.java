package com.example.ticketbooking.controllers;

import com.example.ticketbooking.dtos.EventDto;
import com.example.ticketbooking.dtos.SeatDto;
import com.example.ticketbooking.dtos.ShowDto;
import com.example.ticketbooking.services.EventService;
import com.example.ticketbooking.services.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;
    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<List<EventDto>> getAllEvents() {
        List<EventDto> events = eventService.getAllEvents();
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDto> getEventById(@PathVariable Long id) {
        EventDto event = eventService.getEventById(id);
        return ResponseEntity.ok(event);
    }

    @GetMapping("/{id}/shows")
    public ResponseEntity<List<ShowDto>> getShowsByEvent(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<ShowDto> shows = eventService.getShowsByEventAndDate(id, date);
        return ResponseEntity.ok(shows);
    }
}
