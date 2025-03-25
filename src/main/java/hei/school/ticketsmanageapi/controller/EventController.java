package hei.school.ticketsmanageapi.controller;

import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.enums.EventStatus;
import hei.school.ticketsmanageapi.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

@RestController
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/events")
    public ResponseEntity<Page<Event>> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(eventService.findAllEvents(page, size, sortBy, direction));
    }

    @GetMapping("/events/search/title")
    public ResponseEntity<Page<Event>> getEventsByTitle(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(eventService.findEventsByTitle(title, page, size, sortBy, direction));
    }

    @GetMapping("/events/search/location")
    public ResponseEntity<Page<Event>> getEventsByLocation(
            @RequestParam String location,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(eventService.findEventsByLocation(location, page, size, sortBy, direction));
    }

    @GetMapping("/events/search/date")
    public ResponseEntity<Page<Event>> getEventsByDate(
            @RequestParam Date date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(eventService.findEventsByDate(date, page, size, sortBy, direction));
    }

    @GetMapping("/event/{id}")
    public ResponseEntity<Event> getEventById(@PathVariable Long id) {
        Optional<Event> event = eventService.findEventById(id);
        return event.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/event")
    public ResponseEntity<Event> createEvent(@RequestBody Event event) {
        return ResponseEntity.ok(eventService.saveEvent(event));
    }

    @PostMapping("/event/batch")
    public ResponseEntity<List<Event>> createMultipleEvents(@RequestBody List<Event> events) {
        return ResponseEntity.ok(eventService.saveEvents(events));
    }

    @PutMapping("/events/{id}")
    public ResponseEntity<String> updateEvent(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam Date date,
            @RequestParam String location) {
        try {
            eventService.updateEvent(id, title, description, date, location);
            return ResponseEntity.ok("Event updated successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/event/{id}/status")
    public ResponseEntity<String> updateEventStatus(
            @PathVariable Long id,
            @RequestParam EventStatus status) {
        try {
            eventService.updateEventStatus(id, status);
            return ResponseEntity.ok("Event status updated successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/event/{id}")
    public ResponseEntity<String> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.ok("Event deleted successfully");
    }
}
