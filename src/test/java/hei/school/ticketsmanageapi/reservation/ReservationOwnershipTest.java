package hei.school.ticketsmanageapi.reservation;

import hei.school.ticketsmanageapi.config.PasswordConfig;
import hei.school.ticketsmanageapi.config.SecurityConfig;
import hei.school.ticketsmanageapi.controller.ApiExceptionHandler;
import hei.school.ticketsmanageapi.controller.ReservationController;
import hei.school.ticketsmanageapi.model.Reservation;
import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.service.JwtKeyProvider;
import hei.school.ticketsmanageapi.service.JwtService;
import hei.school.ticketsmanageapi.service.ReservationService;
import hei.school.ticketsmanageapi.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Un utilisateur ne peut réserver et annuler que pour son propre compte ; un ADMIN pour tout le monde. */
@WebMvcTest(controllers = ReservationController.class)
@Import({SecurityConfig.class, PasswordConfig.class, JwtService.class, JwtKeyProvider.class, ApiExceptionHandler.class})
@TestPropertySource(properties = {
        "security.jwt.secret=test-secret-with-at-least-32-bytes-0123456789",
        "security.jwt.expiration=PT1H",
        "security.cors.allowed-origins=http://localhost:5173"
})
class ReservationOwnershipTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ReservationService reservationService;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private UserDetailsService userDetailsService;

    private String bobToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        var bob = org.springframework.security.core.userdetails.User
                .withUsername("bob@example.com").password("x").authorities("USER").build();
        var admin = org.springframework.security.core.userdetails.User
                .withUsername("admin@example.com").password("x").authorities("ADMIN").build();
        when(userDetailsService.loadUserByUsername("bob@example.com")).thenReturn(bob);
        when(userDetailsService.loadUserByUsername("admin@example.com")).thenReturn(admin);
        bobToken = "Bearer " + jwtService.generateToken(bob);
        adminToken = "Bearer " + jwtService.generateToken(admin);

        when(userService.getUserEmail("bob@example.com")).thenReturn(Optional.of(user(1L)));
        when(userService.getUserEmail("admin@example.com")).thenReturn(Optional.of(user(99L)));
        when(reservationService.createReservation(anyLong(), anyLong(), anyInt())).thenReturn(new Reservation());
    }

    private static User user(Long id) {
        User user = new User();
        user.setIdUser(id);
        return user;
    }

    private static Reservation reservationOwnedBy(Long userId) {
        Reservation reservation = new Reservation();
        reservation.setUser(user(userId));
        return reservation;
    }

    @Test
    void user_can_reserve_for_himself() throws Exception {
        mockMvc.perform(post("/reservation/user/partialSave?userId=1&ticketId=5&quantity=2")
                        .header("Authorization", bobToken))
                .andExpect(status().isOk());
    }

    @Test
    void user_cannot_reserve_for_someone_else() throws Exception {
        mockMvc.perform(post("/reservation/user/partialSave?userId=2&ticketId=5&quantity=2")
                        .header("Authorization", bobToken))
                .andExpect(status().isForbidden());
        verify(reservationService, never()).createReservation(anyLong(), anyLong(), anyInt());
    }

    @Test
    void admin_can_reserve_for_anyone() throws Exception {
        mockMvc.perform(post("/reservation/user/partialSave?userId=2&ticketId=5&quantity=2")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void reserving_requires_authentication() throws Exception {
        mockMvc.perform(post("/reservation/user/partialSave?userId=1&ticketId=5&quantity=2"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void user_can_cancel_his_own_reservation() throws Exception {
        when(reservationService.findReservationById(10L)).thenReturn(Optional.of(reservationOwnedBy(1L)));

        mockMvc.perform(put("/reservation/user/10/cancel").header("Authorization", bobToken))
                .andExpect(status().isOk());
        verify(reservationService).cancelReservation(10L);
    }

    @Test
    void user_cannot_cancel_someone_elses_reservation() throws Exception {
        when(reservationService.findReservationById(11L)).thenReturn(Optional.of(reservationOwnedBy(2L)));

        mockMvc.perform(put("/reservation/user/11/cancel").header("Authorization", bobToken))
                .andExpect(status().isForbidden());
        verify(reservationService, never()).cancelReservation(11L);
    }

    @Test
    void admin_can_cancel_any_reservation() throws Exception {
        mockMvc.perform(put("/reservation/user/11/cancel").header("Authorization", adminToken))
                .andExpect(status().isOk());
        verify(reservationService).cancelReservation(11L);
    }

    @Test
    void user_lists_only_his_own_reservations() throws Exception {
        Reservation reservation = reservationOwnedBy(1L);
        reservation.setReservationId(10L);
        reservation.setTicketQuantity(2);
        when(reservationService.getReservationsByUser(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(reservation)));

        mockMvc.perform(get("/reservation/me").header("Authorization", bobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reservationId").value(10))
                .andExpect(jsonPath("$[0].ticketQuantity").value(2));
        verify(reservationService).getReservationsByUser(eq(1L), any(Pageable.class));
    }

    @Test
    void listing_my_reservations_requires_authentication() throws Exception {
        mockMvc.perform(get("/reservation/me")).andExpect(status().isUnauthorized());
    }
}
