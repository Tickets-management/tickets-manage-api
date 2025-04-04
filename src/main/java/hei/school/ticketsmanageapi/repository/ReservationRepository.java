package hei.school.ticketsmanageapi.repository;

import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Reservation;
import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.model.enums.ReservationStatus;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long>, JpaSpecificationExecutor<Reservation> {
    Page<Reservation> findByUser(User user, Pageable pageable);
    Page<Reservation> findByEvent(Event event, Pageable pageable);
    Page<Reservation> findByStatus(ReservationStatus status, Pageable pageable);

    // Parametre de profil utilisateur
    @Query("select u from User u where u.idUser = :userId")
    Optional<User> findUserProfile(@Param("userId") Long userId);

    // admin::update status
    @Modifying
    @Transactional
    @Query("update Reservation r set r.status = :status where r.reservationId = :reservationId")
    void updateReservationStatus(@Param("reservationId") Long reservationId, @Param("status") ReservationStatus status);

    // Affiche le type de billet, les détails de l'événement et la date de mes réservations
    @Query("select r.reservationDate, r.ticketQuantity, t.type, " +
            "e.title, e.location, e.description, e.status, e.date " +
            "from Reservation r " +
            "left join r.ticket t " +
            "left join t.event e " +
            "where r.user.idUser = :userId " +
            "order by e.date desc")
    List<Object[]> findReservationDetailsByUser(@Param("userId") Long userId);


    // List des evenements passé et à venir dans mes reservations
    @Query("select distinct r.event from Reservation r where r.user.idUser = :userId")
    List<Event> findAllReservedEventsByUser(@Param("userId") Long userId);


    //List des événements à venir dans mes reservations
    @Query("select distinct r.event from Reservation r " +
            "where r.event.date >= CURRENT_DATE " +
            "and r.user.idUser = :userId")
    List<Event> findUpcomingReservedEventsByUser(@Param("userId") Long userId);

    //List des évènements passé
    @Query("select distinct r.event from Reservation r " +
            "where r.event.date < CURRENT_DATE " +
            "and r.user.idUser = :userId")
    List<Event> findPastReservedEventsByUser(@Param("userId") Long userId);

    // Annuler ma reservation
    @Modifying
    @Query("delete from Reservation r where r.user.idUser = :userId " +
            "and r.event.eventId = :eventId " +
            "and r.event.date >= CURRENT_DATE")
    void cancelReservation(@Param("userId") Long userId, @Param("eventId") Long eventId);

    @Query("select count(r) from Reservation r")
    int getTotalReservations();

}
