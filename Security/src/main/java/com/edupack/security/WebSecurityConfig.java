package com.edupack.security;

import com.edupack.security.jwt.JwtAuthenticationEntryPoint;
import com.edupack.security.jwt.JwtRequestFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.security
 * @DATE : 06/24/2025
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor // Use constructor injection for all final fields
public class WebSecurityConfig {

    // --- Dependencies are injected here by Spring via the constructor ---
    private final JwtRequestFilter jwtRequestFilter;
    private final AuthenticationProvider authenticationProvider;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final CorsConfigurationSource corsConfigurationSource; // The bean from your other config class
    private final FunctionPermissionAuthorizationManager functionPermissionAuthorizationManager;

    private static final String[] PUBLIC_URLS = {
            "/auth/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/actuator/**",
            "/v1/license/status",
            "/v1/user/preferences",
            "/v1/user/preferences/**",
            "/v1/parameters/holidays-definition/all-holiday-definitions",
            "/api/monitor/**",
            "/error",
            "/error/**",
            "/v1/hr/recruitment/all-job-vacancies",
            "/v1/hr/recruitment/job-vacants/all-job-vacancies",
            "/v1/hr/recruitment/create-applicant-details",
            "/api/v1/admissions/public/**",
            "/v1/hostel/student/**",
            "/v1/security/two-factor/**",
            "/v1/security/change-password",
            "/v1/license-server/verify",
            "/seed/docs/**",
            "/v1/security/password-change-requests/**"
    };

    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Enable CORS using the custom configuration source bean
                .cors(cors -> cors.configurationSource(corsConfigurationSource))

                // 2. Disable CSRF because we use stateless JWT
                .csrf(AbstractHttpConfigurer::disable)

                // 3. Configure authorization rules
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_URLS).permitAll()
                        .anyRequest().access(functionPermissionAuthorizationManager)
                )

                // 4. Set session management to STATELESS
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 5. Set custom entry point for authentication errors
                .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(jwtAuthenticationEntryPoint))

                // 6. Set the custom authentication provider
                .authenticationProvider(authenticationProvider)

                // 7. Add the JWT filter to the chain
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}