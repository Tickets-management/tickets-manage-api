package hei.school.ticketsmanageapi.service;

import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.model.TicketSales;
import hei.school.ticketsmanageapi.repository.TicketSalesRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TicketSalesService {
    private final TicketSalesRepository ticketSalesRepository;

    public TicketSalesService(TicketSalesRepository ticketSalesRepository) {
        this.ticketSalesRepository = ticketSalesRepository;
    }

    public Page<TicketSales> findAllTickets(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ticketSalesRepository.findAll(pageable);
    }

    public Optional<TicketSales> findTicketSalesById(Long id) {
        TicketSales ticket = ticketSalesRepository.findByTicketSalesId(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        return ticketSalesRepository.findByTicketSalesId(id);
    }

    public TicketSales createTicket(TicketSales ticket) {
        return ticketSalesRepository.save(ticket);
    }

    @Transactional
    public void updateTicketSales(Long ticketId, int soldQuantity) {
        TicketSales ticket = ticketSalesRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket sales not found"));
        ticket.setSoldQuantity(soldQuantity);
        ticketSalesRepository.save(ticket);
    }

    public void deleteTicket(Long id) {
        ticketSalesRepository.deleteById(id);
    }

    public int getTotalTicketSales(Long id) {
        return ticketSalesRepository.getTotalTicketSales(id);
    }
}
