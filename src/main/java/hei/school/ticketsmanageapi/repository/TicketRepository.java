package hei.school.ticketsmanageapi.repository;

import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Page<Ticket> findAll(Pageable pageable);
    List<Ticket> findByEvent(Event event);
    Optional<Ticket> findById(Long ticketId);
}
