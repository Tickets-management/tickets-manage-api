package hei.school.ticketsmanageapi.service;

import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Reservation;
import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.model.enums.ReservationStatus;
import hei.school.ticketsmanageapi.repository.EventRepository;
import hei.school.ticketsmanageapi.repository.ReservationRepository;
import hei.school.ticketsmanageapi.repository.TicketRepository;
import hei.school.ticketsmanageapi.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;

    public ReservationService(ReservationRepository ReservationRepository, UserRepository UserRepository, TicketRepository TicketRepository, EventRepository EventRepository) {
        this.reservationRepository = ReservationRepository;
        this.userRepository = UserRepository;
        this.ticketRepository = TicketRepository;
        this.eventRepository = EventRepository;
    }

    // Création d’une réservation
    @Transactional
    public Reservation createReservation(Long userId, Long ticketId, int quantity) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        // Vérifier la disponibilité
        if (ticket.getAvailableQuantity() < quantity) {
            throw new RuntimeException("Not enough tickets available");
        }

        // Vérifier la limite par utilisateur
        if (quantity > ticket.getMaxPerUser()) {
            throw new RuntimeException("Quantity exceeds the purchase limit per user");
        }

        // Mettre à jour la quantité de tickets disponibles
        ticket.setAvailableQuantity(ticket.getAvailableQuantity() - quantity);
        ticketRepository.save(ticket);

        // Créer et enregistrer la réservation
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setTicket(ticket);
        reservation.setTicketQuantity(quantity);
        reservation.setReservationDate(new Timestamp(System.currentTimeMillis()));
        reservation.setStatus(ReservationStatus.Pending);
        return reservationRepository.save(reservation);
    }

    // Récupérer les réservations d’un utilisateur
    public Page<Reservation> getReservationsByUser(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return reservationRepository.findByUser(user, pageable);
    }

    // Annuler une réservation (seulement si l’événement est à venir)
    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

        // Vérifier si l’événement est à venir
        if (reservation.getTicket().getEvent().getDate().before(new Timestamp(System.currentTimeMillis()))) {
            throw new RuntimeException("Cannot cancel a past event reservation");
        }

        // Rendre les tickets disponibles à nouveau
        Ticket ticket = reservation.getTicket();
        ticket.setAvailableQuantity(ticket.getAvailableQuantity() + reservation.getTicketQuantity());
        ticketRepository.save(ticket);

        // Mettre à jour le statut de la réservation
        reservation.setStatus(ReservationStatus.Rejected);
        reservationRepository.save(reservation);
    }

    public Page<Reservation> findReservationsByEvent(Long eventId, Pageable pageable) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return reservationRepository.findByEvent(event, pageable);
    }

    public Page<Reservation> findReservationsByStatus(ReservationStatus status, Pageable pageable) {
        return reservationRepository.findByStatus(status, pageable);
    }

    public Reservation saveReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    public Optional<Reservation> findReservationById(Long id) {
        return reservationRepository.findById(id);
    }

    public void deleteReservation(Long id) {
        reservationRepository.deleteById(id);
    }
}
