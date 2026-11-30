package hei.school.ticketsmanageapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Encodeur de mots de passe, séparé de {@link SecurityConfig} pour éviter les dépendances circulaires
 * (UserService en a besoin, et la configuration de sécurité dépend des services).
 */
@Configuration
public class PasswordConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
