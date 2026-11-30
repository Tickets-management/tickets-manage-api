package hei.school.ticketsmanageapi.service;

import hei.school.ticketsmanageapi.exception.ConflictException;
import hei.school.ticketsmanageapi.exception.ResourceNotFoundException;
import hei.school.ticketsmanageapi.model.*;
import hei.school.ticketsmanageapi.model.enums.EventStatus;
import hei.school.ticketsmanageapi.model.enums.ReservationStatus;
import hei.school.ticketsmanageapi.repository.EventRepository;
import hei.school.ticketsmanageapi.repository.ReservationRepository;
import hei.school.ticketsmanageapi.repository.TicketRepository;
import hei.school.ticketsmanageapi.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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

    public Page<Reservation> findAllReservations(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return reservationRepository.findAll(pageable);
    }

    // Création d’une réservation
    @Transactional
    public Reservation createReservation(Long userId, Long ticketId, int quantity) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        // une quantité nulle ou négative augmenterait le stock
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        // Seuls les événements publiés et pas encore passés sont en vente
        Event event = ticket.getEvent();
        if (event == null || event.getStatus() != EventStatus.Published
                || event.getDate() == null || event.getDate().isBefore(LocalDate.now())) {
            throw new ConflictException("Tickets for this event are not on sale");
        }

        // Vérifier la disponibilité
        if (ticket.getAvailableQuantity() < quantity) {
            throw new ConflictException("Not enough tickets available");
        }

        // Vérifier la limite par utilisateur
        if (quantity > ticket.getMaxPerUser()) {
            throw new IllegalArgumentException("Quantity exceeds the purchase limit per user");
        }

        // Mettre à jour la quantité de tickets disponibles
        ticket.setAvailableQuantity(ticket.getAvailableQuantity() - quantity);
        ticketRepository.save(ticket);

        // Créer et enregistrer la réservation
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setTicket(ticket);
        reservation.setEvent(ticket.getEvent());
        reservation.setTicketQuantity(quantity);
        reservation.setReservationDate(new Timestamp(System.currentTimeMillis()));
        reservation.setStatus(ReservationStatus.Pending);
        return reservationRepository.save(reservation);
    }

    // Récupérer les réservations d’un utilisateur
    public Page<Reservation> getReservationsByUser(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return reservationRepository.findByUser(user, pageable);
    }

    // Annuler une réservation (seulement si l’événement est à venir)
    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        // déjà annulée : ne pas rendre les billets une seconde fois
        if (reservation.getStatus() == ReservationStatus.Rejected) {
            throw new ConflictException("Reservation is already cancelled");
        }

        // Vérifier si l’événement est à venir
        // un événement du jour ou passé ne peut plus être annulé
        if (!reservation.getTicket().getEvent().getDate().isAfter(LocalDate.now())) {
            throw new ConflictException("Cannot cancel a past event reservation");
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
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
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

    // Récupérer le profil utilisateur
    public Optional<User> getUserProfile(Long userId) {
        return reservationRepository.findUserProfile(userId);
    }

    // Récupérer tous les événements réservés par l'utilisateur
    public List<Event> getAllReservedEvents(Long userId) {
        return reservationRepository.findAllReservedEventsByUser(userId);
    }

    // Récupérer les détails des réservations
    public List<Object[]> getReservationDetails(Long userId) {
        return reservationRepository.findReservationDetailsByUser(userId);
    }

    // Récupérer les événements à venir
    public List<Event> getUpcomingReservations(Long userId) {
        return reservationRepository.findUpcomingReservedEventsByUser(userId);
    }

    // Récupérer les événements passés
    public List<Event> getPastReservations(Long userId) {
        return reservationRepository.findPastReservedEventsByUser(userId);
    }

    // Annuler une réservation (Seulement si l'événement est à venir)
    public void cancelReservation(Long userId, Long eventId) {
        reservationRepository.cancelReservation(userId, eventId);
    }

    public int findTotalReservations() {
        return reservationRepository.getTotalReservations();
    }

    public Page<Reservation> findReservations(Long eventId, String user, String ticketType, Pageable pageable) {
        Specification<Reservation> spec = Specification.unrestricted();

        if (eventId != null) {
            spec = spec.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("event").get("eventId"), eventId));
        }

        if (user != null) {
            spec = spec.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.like(root.get("user").get("name"), "%" + user + "%"));
        }

        if (ticketType != null) {
            spec = spec.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("ticket").get("type"), ticketType));
        }

        return reservationRepository.findAll(spec, pageable);
    }

    @Transactional
    public void updateReservationStatus(Long reservationId, ReservationStatus status) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(reservationId);

        if (reservationOpt.isPresent()) {
            reservationRepository.updateReservationStatus(reservationId, status);
        } else {
            throw new EntityNotFoundException("Reservation with ID " + reservationId + " not found");
        }
    }

}
