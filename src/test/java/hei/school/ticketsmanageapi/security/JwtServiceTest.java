package hei.school.ticketsmanageapi.security;

import hei.school.ticketsmanageapi.service.JwtKeyProvider;
import hei.school.ticketsmanageapi.service.JwtService;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private static final String SECRET = "test-secret-with-at-least-32-bytes-0123456789";

    private final JwtService jwtService = new JwtService(new JwtKeyProvider(SECRET, Duration.ofHours(8)));
    private final UserDetails alice = User.withUsername("alice@example.com").password("x").authorities("ADMIN").build();

    @Test
    void generated_token_is_valid_and_carries_email_and_role() {
        String token = jwtService.generateToken(alice);

        assertTrue(jwtService.isTokenValid(token, alice));
        assertEquals("alice@example.com", jwtService.extractUsername(token));
        assertEquals("ADMIN", jwtService.extractUserRole(token));
    }

    @Test
    void token_is_still_valid_with_a_new_provider_using_the_same_secret() {
        // simule un redémarrage de l'API : la clé ne doit plus changer
        String token = jwtService.generateToken(alice);
        JwtService afterRestart = new JwtService(new JwtKeyProvider(SECRET, Duration.ofHours(8)));

        assertTrue(afterRestart.isTokenValid(token, alice));
    }

    @Test
    void token_signed_with_another_secret_is_rejected() {
        JwtService other = new JwtService(
                new JwtKeyProvider("another-secret-with-at-least-32-bytes-xyz", Duration.ofHours(8)));
        String foreignToken = other.generateToken(alice);

        assertThrows(JwtException.class, () -> jwtService.extractUsername(foreignToken));
    }

    @Test
    void tampered_token_is_rejected() {
        String token = jwtService.generateToken(alice);
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("A") ? "BB" : "AA");

        assertThrows(JwtException.class, () -> jwtService.extractUsername(tampered));
    }

    @Test
    void expiration_comes_from_configuration() {
        assertEquals(Duration.ofHours(8), jwtService.getExpiration());
    }

    @Test
    void short_secret_is_refused_at_startup() {
        assertThrows(IllegalStateException.class, () -> new JwtKeyProvider("too-short", Duration.ofHours(8)));
        assertThrows(IllegalStateException.class, () -> new JwtKeyProvider(null, Duration.ofHours(8)));
    }

    @Test
    void non_positive_expiration_is_refused_at_startup() {
        assertThrows(IllegalStateException.class, () -> new JwtKeyProvider(SECRET, Duration.ZERO));
    }
}
