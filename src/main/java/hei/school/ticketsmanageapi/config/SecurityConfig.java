package hei.school.ticketsmanageapi.config;

import hei.school.ticketsmanageapi.service.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private static final String ADMIN = "ADMIN";

    @Bean
    SecurityFilterChain apiSecurity(
            HttpSecurity http,
            JwtService jwtService,
            UserDetailsService userDetailsService) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(management -> management
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                        // sans jeton valide : 401 (au lieu du 403 par défaut)
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // page d'erreur interne de Spring : sinon un 403 ou un 500 se transforme en 401
                        .requestMatchers("/error").permitAll()

                        // --- public : authentification ---
                        .requestMatchers(HttpMethod.POST, "/users/login", "/users/signup").permitAll()
                        .requestMatchers(HttpMethod.GET, "/users/ping").permitAll()
                        // documentation OpenAPI / Swagger UI
                        .requestMatchers(HttpMethod.GET, "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                        // --- administration (avant les règles publiques en lecture) ---
                        .requestMatchers(
                                "/users/admin/**",
                                "/events/admin/**",
                                "/tickets/admin/**",
                                "/images/admin/**",
                                "/sales/admin/**",
                                "/reservation/admin/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/users/save", "/users/batch").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET,
                                "/reservation/reservations",
                                "/reservation/reservations/**",
                                "/reservation/user/*",
                                "/reservation/event/*",
                                "/sales/count").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/reservation/*").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/events/**", "/tickets/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/events/**", "/tickets/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PATCH, "/events/**", "/tickets/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/events/**", "/tickets/**").hasRole(ADMIN)

                        // --- public : consultation du catalogue ---
                        .requestMatchers(HttpMethod.GET,
                                "/events/**",
                                "/tickets/**",
                                "/images/**",
                                "/sales/ticket/paginate").permitAll()

                        // --- tout le reste (réservations, profil...) : utilisateur connecté ---
                        .anyRequest().authenticated()
                );

        // instancié ici (pas en @Bean) pour qu'il ne soit pas aussi enregistré comme filtre servlet global
        http.addFilterBefore(
                new JwtAuthenticationFilter(jwtService, userDetailsService),
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** CORS centralisé : les origines viennent de {@code CORS_ALLOWED_ORIGINS}. */
    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${security.cors.allowed-origins}") String allowedOrigins) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Origin", "Content-Type", "Accept", "Authorization"));
        config.setExposedHeaders(List.of("X-Total-Count", "Content-Range"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
