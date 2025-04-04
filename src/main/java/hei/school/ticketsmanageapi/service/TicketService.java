package hei.school.ticketsmanageapi.service;

import hei.school.ticketsmanageapi.dto.EventWithTicketsDTO;
import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.repository.EventRepository;
import hei.school.ticketsmanageapi.repository.TicketRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;

    public TicketService(TicketRepository ticketRepository, EventRepository eventRepository) {
        this.ticketRepository = ticketRepository;
        this.eventRepository = eventRepository;
    }

    public Page<Ticket> findAllTickets(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ticketRepository.findAll(pageable);
    }

    public Optional<Ticket> findTicketById(Long id) {
        Ticket ticket = ticketRepository.findByTicketId(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        return ticketRepository.findByTicketId(id);
    }

    public List<Ticket> getTicketsByEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return ticketRepository.findByEvent(event);
    }

    // Création d’un ticket
    public Ticket createTicket(Ticket ticket) {
        return ticketRepository.save(ticket);
    }

    // Mise à jour d’un ticket
    @Transactional
    public void updateTicket(Long ticketId, Double price, Integer availableQuantity, Integer maxPerUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        ticket.setPrice(price);
        ticket.setAvailableQuantity(availableQuantity);
        ticket.setMaxPerUser(maxPerUser);
        ticketRepository.save(ticket);
    }

    // Suppression d’un ticket
    public void deleteTicket(Long ticketId) {
        ticketRepository.deleteById(ticketId);
    }

    // Activer / Désactiver la vente d’un ticket en définissant sa disponibilité
    @Transactional
    public void toggleTicketAvailability(Long ticketId, boolean isAvailable) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        ticket.setAvailableQuantity(isAvailable ? ticket.getAvailableQuantity() : 0);
        ticketRepository.save(ticket);
    }

    public int findTotalTickets() {
        return ticketRepository.getTotalTickets();
    }

    public List<EventWithTicketsDTO> getAllTicketsGroupedByEvent(int page, int size, String sortBy, String sortOrder, String filter) {
        Pageable pageable;
        if (sortBy != null && sortOrder != null) {
            Sort sort = Sort.by(Sort.Order.by(sortBy));
            sort = sortOrder.equalsIgnoreCase("desc") ? sort.descending() : sort.ascending();
            pageable = PageRequest.of(page, size, sort);
        } else {
            pageable = PageRequest.of(page, size);
        }

        Page<Ticket> tickets;
        if (filter != null && !filter.isEmpty()) {
            // Filtrage par titre d'événement ou type de billet
            tickets = ticketRepository.findByEvent_TitleContainingOrTypeContaining(filter, filter, pageable);
        } else {
            tickets = ticketRepository.findAll(pageable);
        }

        // Groupement des tickets par événement
        return tickets.stream()
                .collect(Collectors.groupingBy(Ticket::getEvent))
                .entrySet()
                .stream()
                .map(entry -> new EventWithTicketsDTO(
                        entry.getKey().getEventId(),
                        entry.getKey().getTitle(),
                        entry.getValue()
                ))
                .collect(Collectors.toList());
    }


}
