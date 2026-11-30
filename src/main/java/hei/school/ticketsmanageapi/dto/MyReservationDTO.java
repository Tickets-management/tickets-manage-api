package hei.school.ticketsmanageapi.dto;

import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Reservation;
import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.model.enums.ReservationStatus;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Une réservation vue par son propriétaire : le billet et l'événement sont aplatis
 * (l'entité {@link Reservation} ne sérialise pas l'événement).
 */
public record MyReservationDTO(
        Long reservationId,
        ReservationStatus status,
        int ticketQuantity,
        Timestamp reservationDate,
        Long ticketId,
        String ticketType,
        double unitPrice,
        double amount,
        Long eventId,
        String eventTitle,
        LocalDate eventDate,
        LocalTime eventTime,
        String eventLocation) {

    public static MyReservationDTO from(Reservation reservation) {
        Ticket ticket = reservation.getTicket();
        Event event = ticket != null && ticket.getEvent() != null ? ticket.getEvent() : reservation.getEvent();
        double unitPrice = ticket != null ? ticket.getPrice() : 0;
        return new MyReservationDTO(
                reservation.getReservationId(),
                reservation.getStatus(),
                reservation.getTicketQuantity(),
                reservation.getReservationDate(),
                ticket != null ? ticket.getTicketId() : null,
                ticket != null && ticket.getType() != null ? ticket.getType().name() : null,
                unitPrice,
                unitPrice * reservation.getTicketQuantity(),
                event != null ? event.getEventId() : null,
                event != null ? event.getTitle() : null,
                event != null ? event.getDate() : null,
                event != null ? event.getTime() : null,
                event != null ? event.getLocation() : null);
    }
}
