package hei.school.ticketsmanageapi.repository;

import hei.school.ticketsmanageapi.model.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.sql.Date;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    Page<Event> findByDate(Date date, Pageable pageable);
    Page<Event> findByLocationContainingIgnoreCase(String location, Pageable pageable);
    Page<Event> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    @Query("SELECT e FROM Event e WHERE e.status = :status")
    Page<Event> findByStatus(String status, Pageable pageable);

}
