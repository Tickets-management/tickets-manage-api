package hei.school.ticketsmanageapi.service;

import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Fournit la clé de signature des jetons JWT et leur durée de validité.
 * <p>
 * La clé vient de la configuration ({@code JWT_SECRET}) : elle reste la même entre deux redémarrages
 * et entre plusieurs instances de l'API, contrairement à une clé générée en mémoire au démarrage.
 */
@Component
public class JwtKeyProvider {
    static final int MIN_SECRET_LENGTH = 32;

    private final SecretKey signingKey;
    private final Duration expiration;

    public JwtKeyProvider(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.expiration}") Duration expiration) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_LENGTH) {
            throw new IllegalStateException(
                    "JWT_SECRET must be at least " + MIN_SECRET_LENGTH + " bytes long (e.g. `openssl rand -base64 48`)");
        }
        if (expiration == null || expiration.isNegative() || expiration.isZero()) {
            throw new IllegalStateException("JWT_EXPIRATION must be a positive ISO-8601 duration (e.g. PT8H)");
        }
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    public SecretKey getSigningKey() {
        return signingKey;
    }

    public Duration getExpiration() {
        return expiration;
    }
}
