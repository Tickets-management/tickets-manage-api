package hei.school.ticketsmanageapi.controller;

import hei.school.ticketsmanageapi.dto.EventWithTicketsDTO;
import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tickets")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // public
    @GetMapping("/ticket/paginate")
    public Page<Ticket> getAllTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "ticketId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ticketService.findAllTickets(page, size, sortBy, direction);
    }

    // public
    @GetMapping("/ticket/{id}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable Long id) {
        return ticketService.findTicketById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/events/grouped")
    public ResponseEntity<List<EventWithTicketsDTO>> getAllTicketsGroupedByEvent(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder,
            @RequestParam(required = false) String filter
    ) {
        return ResponseEntity.ok(ticketService.getAllTicketsGroupedByEvent(page, size, sortBy, sortOrder, filter));
    }

    // public
    @GetMapping("/ticket/event/{eventId}")
    public ResponseEntity<List<Ticket>> getTicketsByEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(ticketService.getTicketsByEvent(eventId));
    }

    // admin
    @PostMapping("/ticket")
    public ResponseEntity<Ticket> createTicket(@RequestBody Ticket ticket) {
        return ResponseEntity.ok(ticketService.createTicket(ticket));
    }

    // admin
    @PutMapping("/{ticketId}")
    public ResponseEntity<String> updateTicket(
            @PathVariable Long ticketId,
            @RequestParam Double price,
            @RequestParam Integer availableQuantity,
            @RequestParam Integer maxPerUser) {
        ticketService.updateTicket(ticketId, price, availableQuantity, maxPerUser);
        return ResponseEntity.ok("Ticket updated successfully");
    }

    // admin
    @PutMapping("/{ticketId}/toggle")
    public ResponseEntity<String> toggleTicketAvailability(@PathVariable Long ticketId, @RequestParam boolean isAvailable) {
        ticketService.toggleTicketAvailability(ticketId, isAvailable);
        return ResponseEntity.ok("Ticket availability updated successfully");
    }

    // admin
    @DeleteMapping("/{ticketId}")
    public ResponseEntity<String> deleteTicket(@PathVariable Long ticketId) {
        ticketService.deleteTicket(ticketId);
        return ResponseEntity.ok("Ticket deleted successfully");
    }

    // admin
    @GetMapping("/admin/count/tickets")
    public ResponseEntity<Integer> getTotalTickets() {
        int totalTicket = ticketService.findTotalTickets();
        return ResponseEntity.ok(totalTicket);
    }
}
