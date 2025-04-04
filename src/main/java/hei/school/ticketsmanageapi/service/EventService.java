package hei.school.ticketsmanageapi.service;

import hei.school.ticketsmanageapi.dto.EventDTO;
import hei.school.ticketsmanageapi.dto.EventWithTicketsDTO;
import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.model.enums.EventStatus;
import hei.school.ticketsmanageapi.repository.EventRepository;
import hei.school.ticketsmanageapi.repository.TicketRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EventService {
    @Autowired
    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;

    public EventService(EventRepository eventRepository, TicketRepository ticketRepository) {
        this.eventRepository = eventRepository;
        this.ticketRepository = ticketRepository;
    }

    public Page<EventDTO> getAllEvents(int page, int size, String sortBy, String direction,
                                        String location, EventStatus status, String title) {
        Pageable pageable = PageRequest.of(page, size, Sort.Direction.fromString(direction), sortBy);

        return eventRepository.findAllEventsAsDTO(
                (location != null && !location.isEmpty()) ? location : null,
                status,
                (title != null && !title.isEmpty()) ? title : null,
                pageable
        );
    }



    public Page<Event> findAllEvents(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return eventRepository.findAll(pageable);
    }

    public Page<Event> findEventsByTitle(String title, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return eventRepository.findByTitleContainingIgnoreCase(title, pageable);
    }

    public Page<Event> findEventsByLocation(String location, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return eventRepository.findByLocationContainingIgnoreCase(location, pageable);
    }

    public Page<Event> findEventsByDate(Date date, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return eventRepository.findByDate(date, pageable);
    }

    public Optional<Event> findEventById(Long id) {
        return eventRepository.findById(id);
    }

    public Event saveEvent(Event event) {
        return eventRepository.save(event);
    }

    public List<Event> saveEvents(List<Event> events) {
        return events.stream().map(eventRepository::save).collect(Collectors.toList());
    }

    public void addTicketToEvent(Long eventId, Ticket ticket) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        event.getTicket().add(ticket); // Add ticket on list
        ticket.setEvent(event); // Associate ticket to event

        ticketRepository.save(ticket); // Save ticket
        eventRepository.save(event); // Save event updated
    }

    @Transactional
    public void updateEvent(Long id, Event updateEvent) {
        Optional<Event> existingEvent = eventRepository.findById(id);
        if (existingEvent.isPresent()) {
            Event event = existingEvent.get();
            if (updateEvent.getTitle() != null) event.setTitle(updateEvent.getTitle());
            if (updateEvent.getDescription() != null) event.setDescription(updateEvent.getDescription());
            if (updateEvent.getDate() != null) event.setDate(updateEvent.getDate());
            if (updateEvent.getLocation() != null) event.setLocation(updateEvent.getLocation());
            if (updateEvent.getTime() != null) event.setTime(updateEvent.getTime());
            eventRepository.save(event);
        } else {
            throw new RuntimeException("Event not found !");
        }
    }

    @Transactional
    public void updateEventStatus(Long id, EventStatus status) {
        Optional<Event> existingEvent = eventRepository.findById(id);
        if (existingEvent.isPresent()) {
            Event event = existingEvent.get();
            event.setStatus(status);
            eventRepository.save(event);
        } else {
            throw new RuntimeException("Event not found !");
        }
    }

    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }

    public int findTotalEvents() {
        return eventRepository.getTotalEvents();
    }

}
