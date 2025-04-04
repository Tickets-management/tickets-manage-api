package hei.school.ticketsmanageapi.repository;

import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.model.TicketSales;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TicketSalesRepository extends JpaRepository<TicketSales, Long> {
    Page<TicketSales> findAll(Pageable pageable);
    Optional<TicketSales> findByTicketSalesId(Long ticketId);

    @Query("select count(t) from TicketSales t")
    int getTotalTicketSales(Long ticketId);
}
