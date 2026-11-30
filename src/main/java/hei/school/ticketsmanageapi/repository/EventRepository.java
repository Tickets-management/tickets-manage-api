package hei.school.ticketsmanageapi.repository;

import hei.school.ticketsmanageapi.dto.EventDTO;
import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.model.enums.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    @Query("SELECT new hei.school.ticketsmanageapi.dto.EventDTO(" +
            "e.eventId, e.date, e.description, e.location, e.time, e.status, e.title, o.name, e.created_at) " +
            "FROM Event e " +
            "LEFT JOIN e.id_organizer o " +
            "WHERE (:location IS NULL OR e.location LIKE %:location%) " +
            "AND (:status IS NULL OR e.status = :status) " +
            "AND (:title IS NULL OR e.title LIKE %:title%)")
    Page<EventDTO> findAllEventsAsDTO(
            @Param("location") String location,
            @Param("status") EventStatus status,
            @Param("title") String title,
            Pageable pageable);





    Page<Event> findByDate(LocalDate date, Pageable pageable);
    Page<Event> findByLocationContainingIgnoreCase(String location, Pageable pageable);
    Page<Event> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    @Query("select e from Event e where e.status = :status")
    Page<Event> findByStatus(String status, Pageable pageable);

    @Query("select count(e) from Event e")
    int getTotalEvents();
}
