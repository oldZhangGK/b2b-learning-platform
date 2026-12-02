package com.b2b.learning.learning.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// Role-based rules per ADR-002. Fine-grained DB checks (enrolled/assigned scope)
// are enforced inside the controllers, not here.
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           JwtAuthenticationFilter jwtFilter) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**").permitAll()

                // Courses — coarse-grained role gate
                .requestMatchers(HttpMethod.POST,   "/api/courses").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.POST,   "/api/courses/*/publish").hasAnyAuthority("ADMIN", "INSTRUCTOR")
                .requestMatchers(HttpMethod.POST,   "/api/courses/*/unpublish").hasAnyAuthority("ADMIN", "INSTRUCTOR")
                .requestMatchers(HttpMethod.PUT,    "/api/courses/*").hasAnyAuthority("ADMIN", "INSTRUCTOR")

                // Instructor assignments — ADMIN only
                .requestMatchers(HttpMethod.POST,   "/api/courses/*/instructors").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/courses/*/instructors/*").hasAuthority("ADMIN")

                // Enrollments — ADMIN only for imports and explicit revocations
                .requestMatchers("/api/enrollments/import/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/courses/*/enrollments/*").hasAuthority("ADMIN")

                // Videos — write paths require ADMIN or INSTRUCTOR
                .requestMatchers(HttpMethod.POST,   "/api/courses/*/videos").hasAnyAuthority("ADMIN", "INSTRUCTOR")
                .requestMatchers(HttpMethod.PUT,    "/api/videos/*").hasAnyAuthority("ADMIN", "INSTRUCTOR")
                .requestMatchers(HttpMethod.POST,   "/api/videos/*/publish").hasAnyAuthority("ADMIN", "INSTRUCTOR")
                .requestMatchers(HttpMethod.POST,   "/api/videos/*/upload-session").hasAnyAuthority("ADMIN", "INSTRUCTOR")

                // All remaining paths require a valid token
                .anyRequest().authenticated()
            )
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
