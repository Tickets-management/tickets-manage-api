package hei.school.ticketsmanageapi.controller;

import hei.school.ticketsmanageapi.dto.MyReservationDTO;
import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.Reservation;
import hei.school.ticketsmanageapi.model.Ticket;
import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.model.enums.ReservationStatus;
import hei.school.ticketsmanageapi.service.ReservationService;
import hei.school.ticketsmanageapi.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/reservation")
public class ReservationController {
    private final ReservationService reservationService;
    private final UserService userService;

    public ReservationController(ReservationService reservationService, UserService userService) {
        this.reservationService = reservationService;
        this.userService = userService;
    }

    @GetMapping("/reservations/paginate")
    public Page<Reservation> getAllReservations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "reservationId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return reservationService.findAllReservations(page, size, sortBy, direction);
    }

    /** Réserver des billets : pour soi-même uniquement, sauf un administrateur. */
    @PostMapping("/user/partialSave")
    public ResponseEntity<Reservation> createReservation(
            @RequestParam Long userId,
            @RequestParam Long ticketId,
            @RequestParam int quantity,
            Authentication authentication) {
        if (!isAdmin(authentication) && !userId.equals(currentUserId(authentication))) {
            throw new AccessDeniedException("You can only make reservations for your own account");
        }
        return ResponseEntity.ok(reservationService.createReservation(userId, ticketId, quantity));
    }

    /** Réservations de l'utilisateur connecté, les plus récentes d'abord. */
    @GetMapping("/me")
    public List<MyReservationDTO> getMyReservations(Authentication authentication) {
        Pageable newestFirst = PageRequest.of(0, 500, Sort.by(Sort.Direction.DESC, "reservationDate"));
        return reservationService.getReservationsByUser(currentUserId(authentication), newestFirst)
                .map(MyReservationDTO::from)
                .getContent();
    }

    // admin authenticated only access
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<Reservation>> getReservationsByUserPaginate(
            @PathVariable Long userId, Pageable pageable) {
        Page<Reservation> reservations = reservationService.getReservationsByUser(userId, pageable);
        return ResponseEntity.ok(reservations);
    }

    /** Annuler une réservation : uniquement les siennes, sauf un administrateur. */
    @PutMapping("/user/{reservationId}/cancel")
    public ResponseEntity<String> cancelReservation(@PathVariable Long reservationId, Authentication authentication) {
        if (!isAdmin(authentication)) {
            Long currentUserId = currentUserId(authentication);
            boolean isOwner = reservationService.findReservationById(reservationId)
                    .map(reservation -> reservation.getUser() != null
                            && currentUserId.equals(reservation.getUser().getIdUser()))
                    .orElse(true); // inexistante : le service répondra 404
            if (!isOwner) {
                throw new AccessDeniedException("You can only cancel your own reservations");
            }
        }
        reservationService.cancelReservation(reservationId);
        return ResponseEntity.ok("Reservation canceled successfully");
    }

    private static boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private Long currentUserId(Authentication authentication) {
        return userService.getUserEmail(authentication.getName())
                .map(User::getIdUser)
                .orElseThrow(() -> new AccessDeniedException("Unknown user"));
    }

    // user
    @GetMapping("/event/{eventId}")
    public ResponseEntity<Page<Reservation>> getReservationsByEvent(
            @PathVariable Long eventId, Pageable pageable) {
        Page<Reservation> reservations = reservationService.findReservationsByEvent(eventId, pageable);
        return ResponseEntity.ok(reservations);
    }

    // admin reservation per event
    @GetMapping("/reservations")
    public ResponseEntity<Page<Reservation>> getReservationsGroupedByEvent(
            @RequestParam(required = false) Long eventId,
            @RequestParam(required = false) String user,
            @RequestParam(required = false) String ticketType,
            @PageableDefault(size = 10, sort = "reservationDate", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<Reservation> reservations = reservationService.findReservations(eventId, user, ticketType, pageable);
        return ResponseEntity.ok(reservations);
    }

    // user
    @GetMapping("/status")
    public Page<Reservation> getReservationsByStatus(@RequestParam ReservationStatus status, Pageable pageable) {
        return reservationService.findReservationsByStatus(status, pageable);
    }

    // admin update status
    @PutMapping("/admin/{reservationId}/status")
    public ResponseEntity<String> updateStatus(
            @PathVariable Long reservationId,
            @RequestParam ReservationStatus status) {
        try {
            reservationService.updateReservationStatus(reservationId, status);
            return ResponseEntity.ok("Reservation status updated successfully");
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Reservation with ID " + reservationId + " not found");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred: " + e.getMessage());
        }
    }

    // user
    @GetMapping("/{id}")
    public Optional<Reservation> getReservationById(@PathVariable Long id) {
        return reservationService.findReservationById(id);
    }

    // user
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/save")
    public Reservation createReservation(@RequestBody Reservation reservation) {
        return reservationService.saveReservation(reservation);
    }

    @DeleteMapping("/{id}")
    public void deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
    }

    // Récupérer les événements réservés par l'utilisateur
    @GetMapping("/user")
    public ResponseEntity<List<Event>> getUserReservations(Principal principal) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Optional<User> user = userService.getUserEmail(userDetails.getUsername());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(reservationService.getAllReservedEvents(user.get().getIdUser()));
    }

    // Récupérer les détails des réservations
    @GetMapping("/details")
    public ResponseEntity<List<Object[]>> getReservationDetails(Principal principal) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Optional<User> user = userService.getUserEmail(userDetails.getUsername());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(reservationService.getReservationDetails(user.get().getIdUser()));
    }

    // Filtrer les événements à venir
    @GetMapping("/upcoming")
    public ResponseEntity<List<Event>> getUpcomingReservations(Principal principal) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Optional<User> user = userService.getUserEmail(userDetails.getUsername());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(reservationService.getUpcomingReservations(user.get().getIdUser()));
    }

    // Filtrer les événements passés
    @GetMapping("/past")
    public ResponseEntity<List<Event>> getPastReservations(Principal principal) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Optional<User> user = userService.getUserEmail(userDetails.getUsername());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(reservationService.getPastReservations(user.get().getIdUser()));
    }

    // Annuler une réservation (Seulement pour événements futurs)
    @DeleteMapping("/user/{eventId}/cancel")
    public ResponseEntity<String> cancelReservation(@PathVariable Long eventId, Principal principal) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Optional<User> user = userService.getUserEmail(userDetails.getUsername());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        reservationService.cancelReservation(user.get().getIdUser(), eventId);
        return ResponseEntity.ok("Reservation cancelled successfully.");
    }

    // admin only
    @GetMapping("/admin/count/reservations")
    public ResponseEntity<Integer> getTotalReservations() {
        int totalReservation = reservationService.findTotalReservations();
        return ResponseEntity.ok(totalReservation);
    }
}
