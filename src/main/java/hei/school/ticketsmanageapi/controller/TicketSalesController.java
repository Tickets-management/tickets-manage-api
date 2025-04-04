package hei.school.ticketsmanageapi.controller;

import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.model.TicketSales;
import hei.school.ticketsmanageapi.service.TicketSalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sales")
public class TicketSalesController {
    private final TicketSalesService ticketSalesService;

    public TicketSalesController(TicketSalesService ticketSalesService) {
        this.ticketSalesService = ticketSalesService;
    }

    @GetMapping("/ticket/paginate")
    public Page<TicketSales> getAllTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "ticketSalesId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ticketSalesService.findAllTickets(page, size, sortBy, direction);
    }

    // admin
    @GetMapping("/admin/ticket/{id}")
    public ResponseEntity<TicketSales> getTicketById(@PathVariable Long id) {
        return ticketSalesService.findTicketSalesById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // admin
    @PostMapping("/admin/ticket")
    public ResponseEntity<TicketSales> createTicket(@RequestBody TicketSales sales) {
        return ResponseEntity.ok(ticketSalesService.createTicket(sales));
    }

    // admin
    @PutMapping("/admin/{ticketId}")
    public ResponseEntity<String> updateTicket(
            @PathVariable Long ticketId,
            @RequestParam int soldQuantity) {
        ticketSalesService.updateTicketSales(ticketId, soldQuantity);
        return ResponseEntity.ok("Ticket sales updated successfully");
    }

    @DeleteMapping("/admin/{ticketId}")
    public ResponseEntity<String> deleteTicket(@PathVariable Long ticketId) {
        ticketSalesService.deleteTicket(ticketId);
        return ResponseEntity.ok("Ticket deleted successfully");
    }

    @GetMapping("/count")
    public ResponseEntity<Integer> countTickets(@PathVariable Long id) {
        int totalCount =  ticketSalesService.getTotalTicketSales(id);
        return ResponseEntity.ok(totalCount);
    }
}
