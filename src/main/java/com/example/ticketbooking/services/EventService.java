package com.example.ticketbooking.services;

import com.example.ticketbooking.dtos.EventDto;
import com.example.ticketbooking.dtos.ShowDto;
import com.example.ticketbooking.entities.Event;
import com.example.ticketbooking.entities.Show;
import com.example.ticketbooking.entities.ShowStatus;
import com.example.ticketbooking.exceptions.ResourceNotFoundException;
import com.example.ticketbooking.repositories.EventRepository;
import com.example.ticketbooking.repositories.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final ShowRepository showRepository;

    @Transactional(readOnly = true)
    @Cacheable(value = "events", unless = "#result.isEmpty()")
    public List<EventDto> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(this::toEventDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EventDto getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        return toEventDto(event);
    }

    @Transactional(readOnly = true)
    public List<ShowDto> getShowsByEventAndDate(Long eventId, LocalDate date) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        List<Show> shows = showRepository.findByEventAndDateRange(
                eventId,
                startOfDay,
                endOfDay,
                ShowStatus.SCHEDULED);

        return shows.stream()
                .map(this::toShowDto)
                .collect(Collectors.toList());
    }

    private EventDto toEventDto(Event event) {
        return EventDto.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .type(event.getType())
                .language(event.getLanguage())
                .genre(event.getGenre())
                .durationMins(event.getDurationMins())
                .build();
    }

    private ShowDto toShowDto(Show show) {
        return ShowDto.builder()
                .id(show.getId())
                .eventId(show.getEvent().getId())
                .eventTitle(show.getEvent().getTitle())
                .screenId(show.getScreen().getId())
                .screenName(show.getScreen().getName())
                .venueName(show.getScreen().getVenue().getName())
                .venueCity(show.getScreen().getVenue().getCity())
                .startTime(show.getStartTime())
                .endTime(show.getEndTime())
                .basePrice(show.getBasePrice())
                .status(show.getStatus().name())
                .build();
    }
}
