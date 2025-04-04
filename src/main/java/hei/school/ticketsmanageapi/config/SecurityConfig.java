package hei.school.ticketsmanageapi.config;

import hei.school.ticketsmanageapi.repository.UserRepository;
import hei.school.ticketsmanageapi.service.CustomUserDetailsService;
import hei.school.ticketsmanageapi.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Lazy
    @Autowired
    private JwtService jwtService;

    @Lazy
    @Autowired
    private UserDetailsService userDetailsService;

    private final CustomUserDetailsService customUserDetailsService;

    @Autowired
    private final UserRepository userRepository;

    public void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(customUserDetailsService);
    }

    public SecurityConfig(CustomUserDetailsService customUserDetailsService, UserRepository userRepository1) {
        this.customUserDetailsService = customUserDetailsService;
        this.userRepository = userRepository1;
    }

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(management -> management
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        (auth) -> auth
                            /*    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                .requestMatchers(
                                        "/users/login",
                                        "/users/signup",
                                        "/users/register",
                                        "/events/search/**",
                                        "/tickets/paginate",
                                        "/users/ping",
                                        "/sales/ticket/").permitAll()
                                .requestMatchers(
                                        "/users/admin/**",
                                        "/reservation/**",
                                        "/tickets/**",
                                        "/events/**",
                                        "/users/myAccount/**",
                                        "/image/**",
                                        "/sales/admin/**")
                                .hasAuthority("ADMIN")

                                .requestMatchers(
                                        "/reservation/partialSave",
                                        "/reservation/event/",
                                        "/reservation/status",
                                        "/users/myAccount/",
                                        "/reservation/user/  /cancel",
                                        "/reservation/details",
                                        "/reservation/past",
                                        "/reservation/upcoming",
                                        "/reservation/save"
                                ).hasAuthority("USER")*/

                                /////// POUR TEST LES REQUETES D'ABORD /////////////////////////////////////
                                .requestMatchers(
                                        "/**"
                                ).permitAll()
                                /////////////////////////////////////////////////////////////////////////////////////
                                .anyRequest()
                                .authenticated()
                );

        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
/*
    @Bean
    List<InMemoryUserDetailsManager> userDetailsManager() {
        List<hei.school.ticketsmanageapi.model.User> userList = userRepository.findAll();
        List<InMemoryUserDetailsManager> managers = new ArrayList<>();
        for (hei.school.ticketsmanageapi.model.User user : userList) {
            UserDetails userDetails = User.builder()
                    .username(user.getUsername())
                    .password(passwordEncoder().encode(user.getPassword()))
                    .roles(String.valueOf(user.getRole()))
                    .build();
            managers.add(new InMemoryUserDetailsManager(userDetails));
        }
        return managers;
    }*/

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtService, userDetailsService);
    }
}
