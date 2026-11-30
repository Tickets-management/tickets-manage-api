package hei.school.ticketsmanageapi.security;

import hei.school.ticketsmanageapi.config.PasswordConfig;
import hei.school.ticketsmanageapi.config.SecurityConfig;
import hei.school.ticketsmanageapi.controller.ApiExceptionHandler;
import hei.school.ticketsmanageapi.controller.EventController;
import hei.school.ticketsmanageapi.controller.UserController;
import hei.school.ticketsmanageapi.dto.LoginResponse;
import hei.school.ticketsmanageapi.exception.EmailAlreadyUsedException;
import hei.school.ticketsmanageapi.model.Event;
import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.model.enums.Role;
import hei.school.ticketsmanageapi.service.EventService;
import hei.school.ticketsmanageapi.service.JwtKeyProvider;
import hei.school.ticketsmanageapi.service.JwtService;
import hei.school.ticketsmanageapi.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Vérifie les règles d'accès : public, utilisateur connecté, administrateur. */
@WebMvcTest(controllers = {UserController.class, EventController.class})
@Import({SecurityConfig.class, PasswordConfig.class, JwtService.class, JwtKeyProvider.class, ApiExceptionHandler.class})
@TestPropertySource(properties = {
        "security.jwt.secret=test-secret-with-at-least-32-bytes-0123456789",
        "security.jwt.expiration=PT1H",
        "security.cors.allowed-origins=http://localhost:5173"
})
class SecurityRulesTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private EventService eventService;
    @MockitoBean
    private UserDetailsService userDetailsService;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setUp() {
        var admin = org.springframework.security.core.userdetails.User
                .withUsername("admin@example.com").password("x").authorities("ADMIN").build();
        var user = org.springframework.security.core.userdetails.User
                .withUsername("user@example.com").password("x").authorities("USER").build();
        when(userDetailsService.loadUserByUsername("admin@example.com")).thenReturn(admin);
        when(userDetailsService.loadUserByUsername("user@example.com")).thenReturn(user);
        adminToken = "Bearer " + jwtService.generateToken(admin);
        userToken = "Bearer " + jwtService.generateToken(user);

        when(userService.findAllUsers(anyInt(), anyInt(), any(), any())).thenReturn(Page.empty());
        when(eventService.findEventById(anyLong())).thenReturn(Optional.of(new Event()));
    }

    private static int anyInt() {
        return org.mockito.ArgumentMatchers.anyInt();
    }

    // --- public ---

    @Test
    void catalogue_is_public() throws Exception {
        mockMvc.perform(get("/events/event/1")).andExpect(status().isOk());
    }

    @Test
    void login_with_bad_credentials_returns_401() throws Exception {
        when(userService.login(any())).thenReturn(Optional.empty());

        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"a@b.c\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid email or password"));
    }

    @Test
    void login_returns_json_token_and_accepts_react_admin_username_field() throws Exception {
        when(userService.login(any())).thenReturn(Optional.of(new LoginResponse("jwt", "Bearer", 3600, "ADMIN")));

        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin@example.com\",\"password\":\"s3cret\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void signup_with_existing_email_returns_409() throws Exception {
        when(userService.createUser(any())).thenThrow(new EmailAlreadyUsedException("taken@example.com"));

        mockMvc.perform(post("/users/signup").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"T\",\"email\":\"taken@example.com\",\"password\":\"pwd\"}"))
                .andExpect(status().isConflict());
    }

    // --- administration ---

    @Test
    void admin_route_without_token_returns_401() throws Exception {
        mockMvc.perform(get("/users/admin/paginate")).andExpect(status().isUnauthorized());
    }

    @Test
    void admin_route_with_user_token_returns_403() throws Exception {
        mockMvc.perform(get("/users/admin/paginate").header("Authorization", userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_route_with_admin_token_returns_200() throws Exception {
        mockMvc.perform(get("/users/admin/paginate").header("Authorization", adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void deleting_an_event_requires_admin() throws Exception {
        mockMvc.perform(delete("/events/1")).andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/events/1").header("Authorization", userToken)).andExpect(status().isForbidden());
        mockMvc.perform(delete("/events/1").header("Authorization", adminToken)).andExpect(status().isOk());
    }

    @Test
    void creating_users_through_save_requires_admin() throws Exception {
        mockMvc.perform(post("/users/save").header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    // --- jetons invalides ---

    @Test
    void invalid_or_tampered_token_returns_401_not_500() throws Exception {
        mockMvc.perform(get("/users/admin/paginate").header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/users/admin/paginate").header("Authorization", adminToken + "x"))
                .andExpect(status().isUnauthorized());
    }

    // --- profil ---

    @Test
    void a_user_cannot_read_another_users_profile() throws Exception {
        User me = new User();
        me.setIdUser(10L);
        me.setEmail("user@example.com");
        me.setRole(Role.USER);
        when(userService.getUserEmail("user@example.com")).thenReturn(Optional.of(me));

        mockMvc.perform(get("/users/user/11").header("Authorization", userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void password_is_never_returned_in_json() throws Exception {
        User me = new User();
        me.setIdUser(10L);
        me.setEmail("user@example.com");
        me.setPassword("$2a$10$hashhashhashhashhashhashhashhashhashhashhashhashhashh");
        me.setRole(Role.USER);
        when(userService.getUserEmail("user@example.com")).thenReturn(Optional.of(me));
        when(userService.findUserById(10L)).thenReturn(Optional.of(me));

        mockMvc.perform(get("/users/user/10").header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(content().string(not(containsString("$2a$"))));
    }
}
