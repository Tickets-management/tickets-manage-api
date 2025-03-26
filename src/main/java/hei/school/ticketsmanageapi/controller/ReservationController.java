package hei.school.ticketsmanageapi.controller;

import hei.school.ticketsmanageapi.model.Reservation;
import hei.school.ticketsmanageapi.model.enums.ReservationStatus;
import hei.school.ticketsmanageapi.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/reservation")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/partialSave")
    public ResponseEntity<Reservation> createReservation(
            @RequestParam Long userId,
            @RequestParam Long ticketId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(reservationService.createReservation(userId, ticketId, quantity));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<Reservation>> getReservationsByUserPaginate(
            @PathVariable Long userId, Pageable pageable) {
        Page<Reservation> reservations = reservationService.getReservationsByUser(userId, pageable);
        return ResponseEntity.ok(reservations);
    }

    @PutMapping("/{reservationId}/cancel")
    public ResponseEntity<String> cancelReservation(@PathVariable Long reservationId) {
        reservationService.cancelReservation(reservationId);
        return ResponseEntity.ok("Reservation canceled successfully");
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<Page<Reservation>> getReservationsByEvent(
            @PathVariable Long eventId, Pageable pageable) {
        Page<Reservation> reservations = reservationService.findReservationsByEvent(eventId, pageable);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/status")
    public Page<Reservation> getReservationsByStatus(@RequestParam ReservationStatus status, Pageable pageable) {
        return reservationService.findReservationsByStatus(status, pageable);
    }

    @GetMapping("/{id}")
    public Optional<Reservation> getReservationById(@PathVariable Long id) {
        return reservationService.findReservationById(id);
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/save")
    public Reservation createReservation(@RequestBody Reservation reservation) {
        return reservationService.saveReservation(reservation);
    }

    @DeleteMapping("/{id}")
    public void deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
    }

}
