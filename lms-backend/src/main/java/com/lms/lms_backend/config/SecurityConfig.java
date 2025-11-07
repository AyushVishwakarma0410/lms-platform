package com.lms.lms_backend.config;

import com.lms.lms_backend.security.JwtAuthenticationFilter;
import com.lms.lms_backend.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter,
                          CustomUserDetailsService customUserDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())  // Disable CSRF since we use JWT
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // --- Allow Swagger UI & API Docs ---
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/swagger-ui.html",
                                "/webjars/**"
                        ).permitAll()

                        // --- Public Auth Endpoints ---
                        .requestMatchers("/api/auth/**").permitAll()

                        // --- Admin Dashboard ---
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // --- Tutor Dashboard ---
                        .requestMatchers("/api/tutor/**").hasRole("TUTOR")

                        // --- Student Dashboard ---
                        .requestMatchers("/api/student/**").hasRole("STUDENT")

                        // --- Shared Access Routes ---
                        .requestMatchers("/api/students/**").hasAnyRole("ADMIN", "TUTOR")
                        .requestMatchers("/api/courses/**").hasAnyRole("ADMIN", "TUTOR")
                        .requestMatchers("/api/enrollments/**").hasAnyRole("ADMIN", "TUTOR", "STUDENT")

                        // --- Everything Else ---
                        .anyRequest().authenticated()
                )
                // Add JWT filter before UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Password encoder bean
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Authentication manager bean
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}

