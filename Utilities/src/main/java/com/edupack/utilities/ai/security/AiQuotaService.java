package com.edupack.utilities.ai.security;

import com.edupack.utilities.ai.tools.AiEntityRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Per-actor AI usage quotas, derived from the interaction audit.
 *
 * <p>Admins are exempt. Limits of zero mean unlimited. Quota lookups are
 * best-effort: if the audit table is unavailable the request is allowed and the
 * failure is logged, so infrastructure issues do not brick the assistant.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiQuotaService {

    private final JdbcTemplate jdbcTemplate;
    private final AiSecurityProperties properties;

    public void enforce(Authentication authentication) {
        if (AiEntityRegistry.isAdmin(authentication)) {
            return;
        }
        String actor = actor(authentication);
        try {
            if (properties.getDailyRequestLimit() > 0) {
                Long count = jdbcTemplate.queryForObject("""
                        SELECT COUNT(*) FROM ai_interaction_audit
                        WHERE actor = ? AND created_at >= date_trunc('day', CURRENT_TIMESTAMP)
                        """, Long.class, actor);
                if (count != null && count >= properties.getDailyRequestLimit()) {
                    throw new AiQuotaExceededException(
                            "Daily AI request limit reached (" + properties.getDailyRequestLimit() + ").");
                }
            }
            if (properties.getDailyTokenLimit() > 0) {
                Long tokens = jdbcTemplate.queryForObject("""
                        SELECT COALESCE(SUM(
                                   (LENGTH(COALESCE(question, '')) + LENGTH(COALESCE(answer, ''))) / 4
                               ), 0)
                        FROM ai_interaction_audit
                        WHERE actor = ? AND created_at >= date_trunc('day', CURRENT_TIMESTAMP)
                        """, Long.class, actor);
                if (tokens != null && tokens >= properties.getDailyTokenLimit()) {
                    throw new AiQuotaExceededException(
                            "Daily AI token budget reached (" + properties.getDailyTokenLimit() + ").");
                }
            }
        } catch (AiQuotaExceededException exception) {
            throw exception;
        } catch (Exception exception) {
            log.warn("AI quota check skipped: {}", exception.getMessage());
        }
    }

    private String actor(Authentication authentication) {
        if (authentication != null && authentication.getName() != null) {
            return authentication.getName();
        }
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        return current == null || current.getName() == null ? "system" : current.getName();
    }
}
