package hei.school.ticketsmanageapi.user;

import hei.school.ticketsmanageapi.dto.LoginResponse;
import hei.school.ticketsmanageapi.exception.EmailAlreadyUsedException;
import hei.school.ticketsmanageapi.model.LoginRequest;
import hei.school.ticketsmanageapi.model.User;
import hei.school.ticketsmanageapi.model.enums.Role;
import hei.school.ticketsmanageapi.repository.UserRepository;
import hei.school.ticketsmanageapi.service.JwtKeyProvider;
import hei.school.ticketsmanageapi.service.JwtService;
import hei.school.ticketsmanageapi.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4); // coût faible : tests rapides
    private final JwtService jwtService = new JwtService(
            new JwtKeyProvider("test-secret-with-at-least-32-bytes-0123456789", Duration.ofHours(8)));
    private UserRepository userRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        userService = new UserService(userRepository, jwtService, passwordEncoder);
    }

    private static User user(long id, String email, String password, Role role) {
        User user = new User();
        user.setIdUser(id);
        user.setName("Test");
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(role);
        return user;
    }

    private static LoginRequest login(String email, String password) {
        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }

    @Test
    void login_with_correct_password_returns_token_and_role() {
        User admin = user(1, "admin@example.com", passwordEncoder.encode("s3cret"), Role.ADMIN);
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));

        Optional<LoginResponse> response = userService.login(login("admin@example.com", "s3cret"));

        assertTrue(response.isPresent());
        assertEquals("ADMIN", response.get().role());
        assertEquals("Bearer", response.get().tokenType());
        assertEquals(Duration.ofHours(8).toSeconds(), response.get().expiresIn());
        assertEquals("admin@example.com", jwtService.extractUsername(response.get().token()));
    }

    @Test
    void login_with_wrong_password_or_unknown_email_fails() {
        User admin = user(1, "admin@example.com", passwordEncoder.encode("s3cret"), Role.ADMIN);
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertTrue(userService.login(login("admin@example.com", "wrong")).isEmpty());
        assertTrue(userService.login(login("nobody@example.com", "s3cret")).isEmpty());
        assertTrue(userService.login(login(null, null)).isEmpty());
    }

    @Test
    void legacy_plain_text_password_is_hashed_on_first_successful_login() {
        User legacy = user(2, "old@example.com", "plain-password", Role.USER);
        when(userRepository.findByEmail("old@example.com")).thenReturn(Optional.of(legacy));

        assertTrue(userService.login(login("old@example.com", "plain-password")).isPresent());

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertNotEquals("plain-password", saved.getValue().getPassword());
        assertTrue(passwordEncoder.matches("plain-password", saved.getValue().getPassword()));
    }

    @Test
    void legacy_plain_text_password_with_wrong_input_is_not_migrated() {
        User legacy = user(2, "old@example.com", "plain-password", Role.USER);
        when(userRepository.findByEmail("old@example.com")).thenReturn(Optional.of(legacy));

        assertTrue(userService.login(login("old@example.com", "nope")).isEmpty());
        verify(userRepository, never()).save(any());
    }

    @Test
    void signup_hashes_password_and_forces_user_role() {
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        User newUser = user(99, "new@example.com", "my-password", Role.ADMIN);

        User created = userService.createUser(newUser);

        assertEquals(Role.USER, created.getRole());
        assertNull(created.getIdUser());
        assertTrue(passwordEncoder.matches("my-password", created.getPassword()));
    }

    @Test
    void signup_with_existing_email_is_rejected() {
        when(userRepository.findByEmail("taken@example.com"))
                .thenReturn(Optional.of(user(1, "taken@example.com", "x", Role.USER)));

        assertThrows(EmailAlreadyUsedException.class,
                () -> userService.createUser(user(0, "taken@example.com", "pwd", Role.USER)));
    }

    @Test
    void signup_without_password_is_rejected() {
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(user(0, "new@example.com", " ", Role.USER)));
    }

    @Test
    void updating_a_user_keeps_password_when_none_is_given() {
        User existing = user(5, "bob@example.com", passwordEncoder.encode("old"), Role.USER);
        String previousHash = existing.getPassword();
        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.of(existing));
        when(userRepository.findById(5L)).thenReturn(Optional.of(existing));

        User update = user(5, "bob@example.com", null, Role.USER);
        update.setName("Bob");
        User saved = userService.saveUser(update);

        assertEquals("Bob", saved.getName());
        assertEquals(previousHash, saved.getPassword());
    }
}
