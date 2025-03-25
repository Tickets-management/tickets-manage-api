package hei.school.ticketsmanageapi.repository;

import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Reservation;
import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.model.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Page<Reservation> findByUser(User user, Pageable pageable);
    Page<Reservation> findByEvent(Event event, Pageable pageable);
    Page<Reservation> findByStatus(ReservationStatus status, Pageable pageable);

    //@Query("select r.reservation_date, r.ticket_quantity, t.available_quantity, t.max_per_user, t.price , t.type, e.title, e. location from reservations r left join tickets t on t.ticket_id = r.ticket_id left join events e on e.event_id = t.event_id order by t.type")
    //List<Reservation> findByTicket_Event(Event event);
}
