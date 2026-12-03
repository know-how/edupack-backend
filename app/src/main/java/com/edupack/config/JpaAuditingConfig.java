package com.edupack.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Enables JPA auditing so the {@code createdBy} / {@code lastModifiedBy} /
 * {@code createdDate} / {@code lastModifiedDate} columns on {@code BaseEntity}
 * are populated automatically on persist and update.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                // Seeded/system-originated records have no authenticated user.
                return Optional.of("system");
            }
            return Optional.ofNullable(authentication.getName());
        };
    }
}
