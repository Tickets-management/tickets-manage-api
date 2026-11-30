package hei.school.ticketsmanageapi.reservation;

import hei.school.ticketsmanageapi.exception.ConflictException;
import hei.school.ticketsmanageapi.exception.ResourceNotFoundException;
import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Reservation;
import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.model.enums.EventStatus;
import hei.school.ticketsmanageapi.model.enums.ReservationStatus;
import hei.school.ticketsmanageapi.repository.EventRepository;
import hei.school.ticketsmanageapi.repository.ReservationRepository;
import hei.school.ticketsmanageapi.repository.TicketRepository;
import hei.school.ticketsmanageapi.repository.UserRepository;
import hei.school.ticketsmanageapi.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {
    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private ReservationService reservationService;

    private User user;
    private Event upcomingEvent;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setIdUser(1L);

        upcomingEvent = new Event();
        upcomingEvent.setEventId(10L);
        upcomingEvent.setDate(LocalDate.now().plusDays(30));
        upcomingEvent.setStatus(EventStatus.Published);

        ticket = new Ticket();
        ticket.setTicketId(100L);
        ticket.setAvailableQuantity(10);
        ticket.setMaxPerUser(4);
        ticket.setEvent(upcomingEvent);
    }

    private void givenUserAndTicket() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(ticketRepository.findById(100L)).thenReturn(Optional.of(ticket));
    }

    private Reservation reservationOf(int quantity, ReservationStatus status, Event event) {
        ticket.setEvent(event);
        Reservation reservation = new Reservation();
        reservation.setReservationId(5L);
        reservation.setTicket(ticket);
        reservation.setTicketQuantity(quantity);
        reservation.setStatus(status);
        return reservation;
    }

    // --- création ---

    @Test
    void reserving_decreases_stock_and_creates_a_pending_reservation_linked_to_the_event() {
        givenUserAndTicket();
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reservation reservation = reservationService.createReservation(1L, 100L, 3);

        assertEquals(7, ticket.getAvailableQuantity());
        assertEquals(3, reservation.getTicketQuantity());
        assertEquals(ReservationStatus.Pending, reservation.getStatus());
        assertSame(user, reservation.getUser());
        assertSame(upcomingEvent, reservation.getEvent());
        assertNotNull(reservation.getReservationDate());
        verify(ticketRepository).save(ticket);
    }

    @Test
    void reserving_more_than_available_is_a_conflict() {
        givenUserAndTicket();
        ticket.setAvailableQuantity(2);

        assertThrows(ConflictException.class, () -> reservationService.createReservation(1L, 100L, 3));
        assertEquals(2, ticket.getAvailableQuantity());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void tickets_of_a_draft_or_past_event_are_not_on_sale() {
        givenUserAndTicket();
        upcomingEvent.setStatus(EventStatus.Draft);
        assertThrows(ConflictException.class, () -> reservationService.createReservation(1L, 100L, 1));

        upcomingEvent.setStatus(EventStatus.Published);
        upcomingEvent.setDate(LocalDate.now().minusDays(1));
        assertThrows(ConflictException.class, () -> reservationService.createReservation(1L, 100L, 1));

        assertEquals(10, ticket.getAvailableQuantity());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void reserving_more_than_the_per_user_limit_is_rejected() {
        givenUserAndTicket();

        assertThrows(IllegalArgumentException.class, () -> reservationService.createReservation(1L, 100L, 5));
        assertEquals(10, ticket.getAvailableQuantity());
    }

    @Test
    void zero_or_negative_quantity_is_rejected_and_never_increases_stock() {
        givenUserAndTicket();

        assertThrows(IllegalArgumentException.class, () -> reservationService.createReservation(1L, 100L, 0));
        assertThrows(IllegalArgumentException.class, () -> reservationService.createReservation(1L, 100L, -5));
        assertEquals(10, ticket.getAvailableQuantity());
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void unknown_user_or_ticket_is_not_found() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> reservationService.createReservation(99L, 100L, 1));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(ticketRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> reservationService.createReservation(1L, 999L, 1));
    }

    // --- annulation ---

    @Test
    void cancelling_an_upcoming_reservation_gives_tickets_back() {
        Reservation reservation = reservationOf(3, ReservationStatus.Pending, upcomingEvent);
        ticket.setAvailableQuantity(7);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(reservation));

        reservationService.cancelReservation(5L);

        assertEquals(10, ticket.getAvailableQuantity());
        assertEquals(ReservationStatus.Rejected, reservation.getStatus());
        verify(reservationRepository).save(reservation);
    }

    @Test
    void cancelling_twice_does_not_give_tickets_back_twice() {
        Reservation reservation = reservationOf(3, ReservationStatus.Rejected, upcomingEvent);
        ticket.setAvailableQuantity(10);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(reservation));

        assertThrows(ConflictException.class, () -> reservationService.cancelReservation(5L));
        assertEquals(10, ticket.getAvailableQuantity());
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void reservations_for_today_or_past_events_cannot_be_cancelled() {
        Event today = new Event();
        today.setDate(LocalDate.now());
        Reservation reservation = reservationOf(2, ReservationStatus.Pending, today);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(reservation));

        assertThrows(ConflictException.class, () -> reservationService.cancelReservation(5L));
        assertEquals(ReservationStatus.Pending, reservation.getStatus());
    }

    @Test
    void cancelling_an_unknown_reservation_is_not_found() {
        when(reservationRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservationService.cancelReservation(404L));
    }
}
