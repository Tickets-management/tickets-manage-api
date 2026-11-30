package hei.school.ticketsmanageapi.event;

import hei.school.ticketsmanageapi.controller.EventController;
import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.model.enums.EventStatus;
import hei.school.ticketsmanageapi.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires du contrôleur des événements (sans Spring, service mocké).
 * Les règles d'accès (public / ADMIN) sont testées dans SecurityRulesTest.
 */
@ExtendWith(MockitoExtension.class)
class EventControllerTest {

    @Mock
    private EventService eventService;

    @InjectMocks
    private EventController eventController;

    private Event sampleEvent;

    @BeforeEach
    void setUp() {
        sampleEvent = event(1L, "Concert");
    }

    private static Event event(Long id, String title) {
        Event event = new Event();
        event.setEventId(id);
        event.setTitle(title);
        event.setDescription("Musical event");
        event.setDate(LocalDate.of(2027, 2, 13));
        event.setTime(LocalTime.of(20, 0));
        event.setLocation("Antananarivo");
        event.setStatus(EventStatus.Published);
        return event;
    }

    @Test
    void lists_events_with_pagination() {
        when(eventService.findAllEvents(0, 10, "date", "asc")).thenReturn(new PageImpl<>(List.of(sampleEvent)));

        ResponseEntity<Page<Event>> response = eventController.getAllEvents(0, 10, "date", "asc");

        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().getTotalElements());
    }

    @Test
    void searches_events_by_title() {
        when(eventService.findEventsByTitle("Concert", 0, 10, "date", "asc"))
                .thenReturn(new PageImpl<>(List.of(sampleEvent)));

        ResponseEntity<Page<Event>> response = eventController.getEventsByTitle("Concert", 0, 10, "date", "asc");

        assertEquals("Concert", response.getBody().getContent().getFirst().getTitle());
    }

    @Test
    void searches_events_by_location() {
        when(eventService.findEventsByLocation("Antananarivo", 0, 10, "date", "asc"))
                .thenReturn(new PageImpl<>(List.of(sampleEvent)));

        ResponseEntity<Page<Event>> response =
                eventController.getEventsByLocation("Antananarivo", 0, 10, "date", "asc");

        assertEquals(1, response.getBody().getTotalElements());
    }

    @Test
    void searches_events_by_date() {
        LocalDate date = LocalDate.of(2027, 2, 13);
        when(eventService.findEventsByDate(date, 0, 10, "date", "asc")).thenReturn(new PageImpl<>(List.of(sampleEvent)));

        ResponseEntity<Page<Event>> response = eventController.getEventsByDate(date, 0, 10, "date", "asc");

        assertEquals(date, response.getBody().getContent().getFirst().getDate());
    }

    @Test
    void returns_event_by_id() {
        when(eventService.findEventById(1L)).thenReturn(Optional.of(sampleEvent));

        ResponseEntity<Event> response = eventController.getEventById(1L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(1L, response.getBody().getEventId());
    }

    @Test
    void returns_404_for_unknown_event() {
        when(eventService.findEventById(2L)).thenReturn(Optional.empty());

        ResponseEntity<Event> response = eventController.getEventById(2L);

        assertEquals(404, response.getStatusCode().value());
        assertNull(response.getBody());
    }

    @Test
    void creating_an_event_sets_its_creation_date() {
        when(eventService.saveEvent(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Instant before = Instant.now();

        ResponseEntity<Event> response = eventController.createEvent(event(null, "Festival"));

        ArgumentCaptor<Event> saved = ArgumentCaptor.forClass(Event.class);
        verify(eventService).saveEvent(saved.capture());
        assertEquals("Festival", response.getBody().getTitle());
        assertNotNull(saved.getValue().getCreated_at());
        assertFalse(saved.getValue().getCreated_at().isBefore(before));
    }

    @Test
    void creates_several_events_at_once() {
        List<Event> events = List.of(event(null, "A"), event(null, "B"));
        when(eventService.saveEvents(events)).thenReturn(events);

        ResponseEntity<List<Event>> response = eventController.createMultipleEvents(events);

        assertEquals(2, response.getBody().size());
    }

    @Test
    void updates_an_event() {
        Event changes = event(null, "New title");

        ResponseEntity<String> response = eventController.updateEvent(1L, changes);

        assertEquals(200, response.getStatusCode().value());
        verify(eventService).updateEvent(1L, changes);
    }

    @Test
    void updating_an_unknown_event_returns_400_with_the_error() {
        Event changes = event(null, "New title");
        doThrow(new RuntimeException("Event not found")).when(eventService).updateEvent(99L, changes);

        ResponseEntity<String> response = eventController.updateEvent(99L, changes);

        assertEquals(400, response.getStatusCode().value());
        assertEquals("Event not found", response.getBody());
    }

    @Test
    void updates_the_event_status() {
        ResponseEntity<String> response = eventController.updateEventStatus(1L, EventStatus.Published);

        assertEquals(200, response.getStatusCode().value());
        verify(eventService).updateEventStatus(1L, EventStatus.Published);
    }

    @Test
    void invalid_status_change_returns_400_with_the_error() {
        doThrow(new RuntimeException("Invalid status")).when(eventService).updateEventStatus(1L, EventStatus.Canceled);

        ResponseEntity<String> response = eventController.updateEventStatus(1L, EventStatus.Canceled);

        assertEquals(400, response.getStatusCode().value());
        assertEquals("Invalid status", response.getBody());
    }

    @Test
    void adds_a_ticket_to_an_event() {
        Ticket ticket = new Ticket();

        ResponseEntity<String> response = eventController.addTicket(1L, ticket);

        assertEquals(200, response.getStatusCode().value());
        verify(eventService).addTicketToEvent(1L, ticket);
    }

    @Test
    void deletes_an_event() {
        ResponseEntity<String> response = eventController.deleteEvent(1L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Event deleted successfully", response.getBody());
        verify(eventService).deleteEvent(1L);
    }

    @Test
    void counts_events() {
        when(eventService.findTotalEvents()).thenReturn(6);

        assertEquals(6, eventController.getTotalEvents().getBody());
    }
}
