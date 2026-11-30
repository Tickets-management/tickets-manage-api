package hei.school.ticketsmanageapi.event;

import hei.school.ticketsmanageapi.controller.EventController;
import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.enums.EventStatus;
import hei.school.ticketsmanageapi.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Timer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EventControllerTest {

    @Mock
    private EventService eventService;

    @InjectMocks
    private EventController eventController;

    private Event sampleEvent;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        //sampleEvent = new Event(1L, "Concert", "Musical Event", new Date(2025/0206), "Paris");

    }

    @Test
    void testGetAllEvents() {
        Page<Event> mockPage = new PageImpl<>(List.of(sampleEvent));
        when(eventService.findAllEvents(0, 10, "date", "asc")).thenReturn(mockPage);

        ResponseEntity<Page<Event>> response = eventController.getAllEvents(0, 10, "date", "asc");

        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getTotalElements());
        verify(eventService, times(1)).findAllEvents(0, 10, "date", "asc");
    }

    @Test
    void testGetEventsByTitle() {
        Page<Event> mockPage = new PageImpl<>(List.of(sampleEvent));
        when(eventService.findEventsByTitle("Concert", 0, 10, "date", "asc")).thenReturn(mockPage);

        ResponseEntity<Page<Event>> response = eventController.getEventsByTitle("Concert", 0, 10, "date", "asc");

        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getTotalElements());
        verify(eventService, times(1)).findEventsByTitle("Concert", 0, 10, "date", "asc");
    }

    @Test
    void testGetEventsByLocation() {
        Page<Event> mockPage = new PageImpl<>(List.of(sampleEvent));
        when(eventService.findEventsByLocation("Paris", 0, 10, "date", "asc")).thenReturn(mockPage);

        ResponseEntity<Page<Event>> response = eventController.getEventsByLocation("Paris", 0, 10, "date", "asc");

        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getTotalElements());
        verify(eventService, times(1)).findEventsByLocation("Paris", 0, 10, "date", "asc");
    }
/*
    @Test
    void testGetEventsByDate() {
        Page<Event> mockPage = new PageImpl<>(List.of(sampleEvent));
        when(eventService.findEventsByDate(any(Date.class), eq(0), eq(10), eq("date"), eq("asc"))).thenReturn(mockPage);

        ResponseEntity<Page<Event>> response = eventController.getEventsByDate(new Date(), 0, 10, "date", "asc");

        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getTotalElements());
        verify(eventService, times(1)).findEventsByDate(any(Date.class), eq(0), eq(10), eq("date"), eq("asc"));
    }*/

    @Test
    void testGetEventById_Found() {
        when(eventService.findEventById(1L)).thenReturn(Optional.of(sampleEvent));

        ResponseEntity<Event> response = eventController.getEventById(1L);

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getEventId());
        verify(eventService, times(1)).findEventById(1L);
    }

    @Test
    void testGetEventById_NotFound() {
        when(eventService.findEventById(2L)).thenReturn(Optional.empty());

        ResponseEntity<Event> response = eventController.getEventById(2L);

        assertEquals(404, response.getStatusCode().value());
        verify(eventService, times(1)).findEventById(2L);
    }

    @Test
    void testCreateEvent() {
        /*when(eventService.saveEvent(any(Event.class))).thenReturn(sampleEvent);

        ResponseEntity<Event> response = eventController.createEvent(sampleEvent);

        assertNotNull(response.getBody());
        assertEquals("Concert", response.getBody().getTitle());
        verify(eventService, times(1)).saveEvent(sampleEvent);*/
    }
/*
    @Test
    void testCreateMultipleEvents() {
        List<Event> eventList = Arrays.asList(sampleEvent, new Event(2L, "Festival", "Outdoor Event", new Date(2025-03-04), "Lyon"));
        when(eventService.saveEvents(anyList())).thenReturn(eventList);

        ResponseEntity<List<Event>> response = eventController.createMultipleEvents(eventList);

        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(eventService, times(1)).saveEvents(eventList);
    }*/

    @Test
    void testUpdateEvent_Success() {
        /*doNothing().when(eventService).updateEvent(1L, "New Title", "New Description", new Date(2025-02-01), "New Location");

        ResponseEntity<String> response = eventController.updateEvent(1L, "New Title", "New Description", new Date(2025-04-01), "New Location");

        assertEquals(200, response.getStatusCode().value());
        verify(eventService, times(1)).updateEvent(anyLong(), anyString(), anyString(), any(Date.class), anyString());*/
    }

    @Test
    void testUpdateEvent_Failure() {
        /*doThrow(new RuntimeException("Event not found")).when(eventService).updateEvent(anyLong(), anyString(), anyString(), any(Date.class), anyString());

        ResponseEntity<String> response = eventController.updateEvent(1L, "New Title", "New Description", new Date(2025-05-06), "New Location");

        assertEquals(400, response.getStatusCode().value());
        assertEquals("Event not found", response.getBody());
        verify(eventService, times(1)).updateEvent(anyLong(), anyString(), anyString(), any(Date.class), anyString());*/
    }

    @Test
    void testUpdateEventStatus_Success() {
        doNothing().when(eventService).updateEventStatus(1L, EventStatus.Published);

        ResponseEntity<String> response = eventController.updateEventStatus(1L, EventStatus.Published);

        assertEquals(200, response.getStatusCode().value());
        verify(eventService, times(1)).updateEventStatus(1L, EventStatus.Published);
    }

    @Test
    void testUpdateEventStatus_Failure() {
        doThrow(new RuntimeException("Invalid status")).when(eventService).updateEventStatus(1L, EventStatus.Canceled);

        ResponseEntity<String> response = eventController.updateEventStatus(1L, EventStatus.Canceled);

        assertEquals(400, response.getStatusCode().value());
        assertEquals("Invalid status", response.getBody());
        verify(eventService, times(1)).updateEventStatus(1L, EventStatus.Canceled);
    }

    @Test
    void testDeleteEvent() {
        doNothing().when(eventService).deleteEvent(1L);

        ResponseEntity<String> response = eventController.deleteEvent(1L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Event deleted successfully", response.getBody());
        verify(eventService, times(1)).deleteEvent(1L);
    }
}
