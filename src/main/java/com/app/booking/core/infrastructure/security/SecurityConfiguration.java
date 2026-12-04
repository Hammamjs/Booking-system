package com.app.booking.core.infrastructure.security;

import com.app.booking.modules.authentication.infrastructure.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfiguration {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(
                        auth ->
                                // public authentication routes
                                auth.requestMatchers(
                                                "/api/v1/auth/registration",
                                                "/api/v1/auth/login",
                                                "/api/v1/auth/login/mobile",
                                                "/api/v1/auth/refresh",
                                                "/api/v1/auth/activate",
                                                "/api/v1/auth/verify-reset-code",
                                                "/api/v1/auth/reset-password"
                                        )

                                        .permitAll()
                                        .requestMatchers(
                                                // admin-only operation
                                                HttpMethod.GET,
                                                "/api/v1/provider"
                                        ).permitAll()
                                        .requestMatchers(
                                                HttpMethod.DELETE,
                                                "/api/v1/provider"
                                        ).hasRole("ADMIN")
                                        .requestMatchers(
                                                HttpMethod.DELETE,
                                                "/api/v1/provider/delete-owner/**"
                                        ).authenticated()
                                        .requestMatchers(
                                                "/api/v1/provider/**"
                                        ).authenticated()
                                        .anyRequest().authenticated()

                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
