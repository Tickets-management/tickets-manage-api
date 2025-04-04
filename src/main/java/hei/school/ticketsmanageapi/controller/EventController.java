package hei.school.ticketsmanageapi.controller;

import hei.school.ticketsmanageapi.dto.EventDTO;
import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.model.enums.EventStatus;
import hei.school.ticketsmanageapi.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.sql.Time;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "http://localhost:5173")
//@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/events")
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/all/page")
    public ResponseEntity<Page<EventDTO>> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) EventStatus status,
            @RequestParam(required = false) String title) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(direction), sortBy));
        Page<EventDTO> events = eventService.getAllEvents(page, size, sortBy, direction,location, status, title);

        return ResponseEntity.ok(events);
    }


    // public
    @GetMapping("/event/paginate")
    public ResponseEntity<Page<Event>> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(eventService.findAllEvents(page, size, sortBy, direction));
    }

    // public
    @GetMapping("/search/title")
    public ResponseEntity<Page<Event>> getEventsByTitle(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(eventService.findEventsByTitle(title, page, size, sortBy, direction));
    }

    // public
    @GetMapping("/search/location")
    public ResponseEntity<Page<Event>> getEventsByLocation(
            @RequestParam String location,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(eventService.findEventsByLocation(location, page, size, sortBy, direction));
    }

    // public
    @GetMapping("/search/date")
    public ResponseEntity<Page<Event>> getEventsByDate(
            @RequestParam Date date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(eventService.findEventsByDate(date, page, size, sortBy, direction));
    }

    // public
    @GetMapping("/event/{id}")
    public ResponseEntity<Event> getEventById(@PathVariable Long id) {
        Optional<Event> event = eventService.findEventById(id);
        return event.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // admin only
    @PostMapping("/event")
    public ResponseEntity<Event> createEvent(@RequestBody Event event) {
        event.setCreated_at(Instant.now());
        return ResponseEntity.ok(eventService.saveEvent(event));
    }

    // admin only
    @PostMapping("/event/batch")
    public ResponseEntity<List<Event>> createMultipleEvents(@RequestBody List<Event> events) {
        return ResponseEntity.ok(eventService.saveEvents(events));
    }

    // admin only
    @PutMapping("/{id}")
    public ResponseEntity<String> updateEvent(
            @PathVariable Long id,
            @RequestBody Event event) {
        try {
            eventService.updateEvent(id, event);
            return ResponseEntity.ok("Event updated successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //admin only
    @GetMapping("/admin/count/events")
    public ResponseEntity<Integer> getTotalEvents() {
        int totalEvents = eventService.findTotalEvents();
        return ResponseEntity.ok(totalEvents);
    }

    // admin only
    @PostMapping("/{eventId}/tickets")
    public ResponseEntity<String> addTicket(@PathVariable Long eventId, @RequestBody Ticket ticket) {
        eventService.addTicketToEvent(eventId, ticket);
        return ResponseEntity.ok("Ticket added on event with success !");
    }

    // admin only
    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateEventStatus(
            @PathVariable Long id,
            @RequestParam EventStatus status) {
        try {
            eventService.updateEventStatus(id, status);
            return ResponseEntity.ok("Event status updated successfully");
        } catch (RuntimeException e) {
            System.out.println("Error be lty a"+ e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // admin only
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.ok("Event deleted successfully");
    }
}
