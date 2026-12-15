package com.edupack.utilities.ai;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Model management for the AI stack.
 *
 * <p>Adds, on top of the provider/model catalogue:
 * <ul>
 *   <li><b>Task routing</b> — map CHAT, EMBEDDING and VISION to a specific
 *       provider/model, with a deterministic fallback chain.</li>
 *   <li><b>Model lifecycle</b> — ACTIVE/INACTIVE/MAINTENANCE state, user
 *       visibility, a default flag and role restrictions.</li>
 *   <li><b>Health history</b> — provider ping results and success rates.</li>
 * </ul>
 */
@Service
public class AiModelManagementService {

    public static final List<String> TASK_TYPES = List.of("CHAT", "EMBEDDING", "VISION");

    private static final Set<String> STATES = Set.of("ACTIVE", "INACTIVE", "MAINTENANCE");

    private final JdbcTemplate jdbcTemplate;

    public AiModelManagementService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ------------------------------------------------------------------
    // Task routing
    // ------------------------------------------------------------------

    public List<TaskMapping> listTaskMappings() {
        return jdbcTemplate.query("""
                SELECT t.task_type, t.provider_id, p.name AS provider_name,
                       t.model_id, m.display_name AS model_name, t.is_active
                FROM ai_task_mapping t
                JOIN ai_providers p ON p.provider_id = t.provider_id
                JOIN ai_models m ON m.provider_id = t.provider_id AND m.model_id = t.model_id
                ORDER BY t.task_type
                """,
                (resultSet, rowNumber) -> new TaskMapping(
                        resultSet.getString("task_type"),
                        resultSet.getString("provider_id"),
                        resultSet.getString("provider_name"),
                        resultSet.getString("model_id"),
                        resultSet.getString("model_name"),
                        resultSet.getBoolean("is_active")
                ));
    }

    @Transactional(timeout = 15)
    public TaskMapping setTaskMapping(String taskType, String providerId, String modelId) {
        String task = normalizeTaskType(taskType);
        String capability = capabilityColumn(task);

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ai_models WHERE provider_id = ? AND model_id = ? AND "
                        + capability + " = TRUE AND state = 'ACTIVE'",
                Integer.class,
                providerId,
                modelId);
        if (count == null || count == 0) {
            throw new IllegalArgumentException(
                    "The selected model does not support " + task + " or is not active.");
        }

        jdbcTemplate.update("""
                INSERT INTO ai_task_mapping (task_type, provider_id, model_id, is_active, updated_at)
                VALUES (?, ?, ?, TRUE, CURRENT_TIMESTAMP)
                ON CONFLICT (task_type) DO UPDATE SET
                    provider_id = EXCLUDED.provider_id,
                    model_id = EXCLUDED.model_id,
                    is_active = TRUE,
                    updated_at = CURRENT_TIMESTAMP
                """,
                task, providerId, modelId);

        return listTaskMappings().stream()
                .filter(mapping -> mapping.taskType().equals(task))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Task mapping could not be saved."));
    }

    @Transactional(timeout = 15)
    public void removeTaskMapping(String taskType) {
        jdbcTemplate.update("DELETE FROM ai_task_mapping WHERE task_type = ?", normalizeTaskType(taskType));
    }

    /**
     * Resolves the model for a task using the priority chain:
     * explicit task mapping, then the default model, then any active model
     * supporting the capability. Returns {@code null} when nothing is
     * available so callers fall back to {@code ai.provider.*} settings.
     */
    public ResolvedModel resolveTask(String taskType) {
        String task = normalizeTaskType(taskType);
        String capability = capabilityColumn(task);

        List<ResolvedModel> resolved = jdbcTemplate.query("""
                SELECT m.provider_id, p.base_url, m.model_id,
                       CASE
                           WHEN t.task_type IS NOT NULL THEN 1
                           WHEN m.is_default THEN 2
                           ELSE 3
                       END AS priority
                FROM ai_models m
                JOIN ai_providers p ON p.provider_id = m.provider_id
                LEFT JOIN ai_task_mapping t
                       ON t.provider_id = m.provider_id
                      AND t.model_id = m.model_id
                      AND t.task_type = ?
                      AND t.is_active = TRUE
                WHERE m.state = 'ACTIVE' AND m.""" + capability + " = TRUE"
                + " ORDER BY priority ASC, m.is_default DESC, m.provider_id ASC, m.model_id ASC LIMIT 1",
                (resultSet, rowNumber) -> new ResolvedModel(
                        task,
                        resultSet.getString("provider_id"),
                        resultSet.getString("base_url"),
                        resultSet.getString("model_id"),
                        switch (resultSet.getInt("priority")) {
                            case 1 -> "TASK_MAPPING";
                            case 2 -> "DEFAULT_MODEL";
                            default -> "ACTIVE_MODEL";
                        }
                ),
                task);

        return resolved.isEmpty() ? null : resolved.getFirst();
    }

    // ------------------------------------------------------------------
    // Model catalogue / lifecycle
    // ------------------------------------------------------------------

    public List<ModelOption> listModels() {
        return jdbcTemplate.query("""
                SELECT m.provider_id, p.name AS provider_name, m.model_id, m.display_name,
                       m.state, m.supports_chat, m.supports_embedding, m.supports_vision,
                       m.visible_to_users, m.is_default, m.allowed_roles
                FROM ai_models m
                JOIN ai_providers p ON p.provider_id = m.provider_id
                ORDER BY p.name, m.display_name
                """,
                (resultSet, rowNumber) -> new ModelOption(
                        resultSet.getString("provider_id"),
                        resultSet.getString("provider_name"),
                        resultSet.getString("model_id"),
                        resultSet.getString("display_name"),
                        resultSet.getString("state"),
                        resultSet.getBoolean("supports_chat"),
                        resultSet.getBoolean("supports_embedding"),
                        resultSet.getBoolean("supports_vision"),
                        resultSet.getBoolean("visible_to_users"),
                        resultSet.getBoolean("is_default"),
                        resultSet.getString("allowed_roles")
                ));
    }

    /** Models the caller may use, honouring visibility and role restrictions. */
    public List<ModelOption> listModelsForUser(Authentication authentication) {
        boolean admin = isAdmin(authentication);
        Set<String> grants = authentication == null
                ? Set.of()
                : authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        return listModels().stream()
                .filter(model -> admin
                        || (model.visibleToUsers() && rolesAllow(model.allowedRoles(), grants)))
                .toList();
    }

    @Transactional(timeout = 15)
    public ModelOption updateModelSettings(String providerId, String modelId,
                                           AiModelSettingsRequest request) {
        String state = request.state() == null ? "ACTIVE" : request.state().trim().toUpperCase(Locale.ROOT);
        if (!STATES.contains(state)) {
            throw new IllegalArgumentException("Unknown model state: " + request.state());
        }
        boolean visible = request.visibleToUsers() == null || request.visibleToUsers();
        boolean isDefault = request.isDefault() != null && request.isDefault();
        String allowedRoles = request.allowedRoles() == null ? "" : request.allowedRoles().trim();

        int updated = jdbcTemplate.update("""
                UPDATE ai_models
                SET state = ?, visible_to_users = ?, is_default = ?, allowed_roles = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE provider_id = ? AND model_id = ?
                """,
                state, visible, isDefault, allowedRoles, providerId, modelId);
        if (updated == 0) {
            throw new IllegalArgumentException("AI model was not found.");
        }
        if (isDefault) {
            // Only one default per capability group: clear the flag on siblings.
            jdbcTemplate.update("""
                    UPDATE ai_models SET is_default = FALSE
                    WHERE provider_id <> ? OR model_id <> ?
                    """, providerId, modelId);
        }
        return getModel(providerId, modelId);
    }

    // ------------------------------------------------------------------
    // Health
    // ------------------------------------------------------------------

    public void recordHealth(String providerId, String modelId, boolean success,
                             int latencyMs, String errorMessage) {
        jdbcTemplate.update("""
                INSERT INTO ai_provider_health
                    (provider_id, model_id, status, latency_ms, success, error_message)
                VALUES (?, ?, ?, ?, ?, ?)
                """,
                providerId,
                modelId,
                success ? "UP" : "DOWN",
                latencyMs,
                success,
                truncate(errorMessage));
        jdbcTemplate.update("""
                UPDATE ai_providers
                SET is_connected = ?, last_tested_at = CURRENT_TIMESTAMP
                WHERE provider_id = ?
                """,
                success, providerId);
    }

    public List<HealthSummary> healthSummaries() {
        List<ProviderRow> providers = jdbcTemplate.query("""
                SELECT provider_id, name, is_connected FROM ai_providers ORDER BY name
                """,
                (resultSet, rowNumber) -> new ProviderRow(
                        resultSet.getString("provider_id"),
                        resultSet.getString("name"),
                        resultSet.getBoolean("is_connected")
                ));

        List<HealthSummary> summaries = new ArrayList<>(providers.size());
        for (ProviderRow provider : providers) {
            summaries.add(summarise(provider));
        }
        return summaries;
    }

    public HealthSummary healthSummary(String providerId) {
        return healthSummaries().stream()
                .filter(summary -> summary.providerId().equals(providerId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("AI provider was not found."));
    }

    public RoutingView routingView() {
        return new RoutingView(listTaskMappings(), listModels(), healthSummaries());
    }

    // ------------------------------------------------------------------
    // Internals
    // ------------------------------------------------------------------

    private HealthSummary summarise(ProviderRow provider) {
        List<Sample> samples = jdbcTemplate.query("""
                SELECT success, latency_ms, status, error_message, checked_at
                FROM ai_provider_health
                WHERE provider_id = ?
                ORDER BY checked_at DESC
                LIMIT 20
                """,
                (resultSet, rowNumber) -> new Sample(
                        resultSet.getBoolean("success"),
                        resultSet.getObject("latency_ms", Integer.class),
                        resultSet.getString("status"),
                        resultSet.getString("error_message"),
                        resultSet.getObject("checked_at", OffsetDateTime.class)
                ),
                provider.providerId());

        if (samples.isEmpty()) {
            return new HealthSummary(provider.providerId(), provider.providerName(),
                    provider.connected(), "UNKNOWN", null, null, 0, null, null);
        }

        Sample latest = samples.getFirst();
        long successes = samples.stream().filter(Sample::success).count();
        double successRate = (double) successes / samples.size();
        return new HealthSummary(provider.providerId(), provider.providerName(),
                provider.connected(), latest.status(), latest.latencyMs(), successRate,
                samples.size(), latest.checkedAt(), latest.error());
    }

    private ModelOption getModel(String providerId, String modelId) {
        return listModels().stream()
                .filter(model -> model.providerId().equals(providerId) && model.modelId().equals(modelId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("AI model was not found."));
    }

    private boolean rolesAllow(String allowedRoles, Set<String> grants) {
        if (allowedRoles == null || allowedRoles.isBlank()) {
            return true;
        }
        for (String role : allowedRoles.split(",")) {
            String trimmed = role.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if ("*".equals(trimmed) || "ALL".equalsIgnoreCase(trimmed)) {
                return true;
            }
            boolean matched = grants.stream()
                    .anyMatch(grant -> grant.equals(trimmed) || grant.startsWith(trimmed + ":"));
            if (matched) {
                return true;
            }
        }
        return false;
    }

    private boolean isAdmin(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_ADMIN") || authority.equals("ADMIN"));
    }

    private String normalizeTaskType(String taskType) {
        String normalized = taskType == null ? "" : taskType.trim().toUpperCase(Locale.ROOT);
        if (!TASK_TYPES.contains(normalized)) {
            throw new IllegalArgumentException("Unknown AI task type: " + taskType);
        }
        return normalized;
    }

    private String capabilityColumn(String task) {
        return switch (task) {
            case "CHAT" -> "supports_chat";
            case "EMBEDDING" -> "supports_embedding";
            case "VISION" -> "supports_vision";
            default -> throw new IllegalArgumentException("Unknown AI task type: " + task);
        };
    }

    private String truncate(String value) {
        if (value == null) {
            return null;
        }
        return value.length() <= 1000 ? value : value.substring(0, 1000);
    }

    private record ProviderRow(String providerId, String providerName, boolean connected) {}

    private record Sample(boolean success, Integer latencyMs, String status,
                          String error, OffsetDateTime checkedAt) {}

    public record TaskMapping(String taskType, String providerId, String providerName,
                              String modelId, String modelName, boolean active) {}

    public record ModelOption(String providerId, String providerName, String modelId,
                              String displayName, String state, boolean supportsChat,
                              boolean supportsEmbedding, boolean supportsVision,
                              boolean visibleToUsers, boolean isDefault, String allowedRoles) {}

    public record ResolvedModel(String taskType, String providerId, String baseUrl,
                                String modelId, String source) {}

    public record HealthSummary(String providerId, String providerName, boolean connected,
                                String lastStatus, Integer latencyMs, Double successRate,
                                int samples, OffsetDateTime lastChecked, String lastError) {}

    public record RoutingView(List<TaskMapping> mappings, List<ModelOption> models,
                              List<HealthSummary> health) {}
}
