package com.edupack.utilities.ai;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.utilities.ai.rag.AiRagProperties;
import com.edupack.utilities.ai.security.AiSecurityProperties;
import com.edupack.utilities.ai.tools.AiToolProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;

/**
 * Runtime AI settings with typed validation, precedence, backup/restore and an
 * audit trail.
 *
 * <p>Precedence: <b>defaults</b> (application.yml / environment, captured from
 * the bound property beans at startup) then <b>database overrides</b>. Values
 * that require a restart to take effect are flagged; everything else is applied
 * live to the property beans so the running services read the new value.
 */
@Service
@Slf4j
public class AiSettingsService {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final Map<String, Definition> registry = new LinkedHashMap<>();
    private final Map<String, Object> defaults = new LinkedHashMap<>();
    private final Map<String, Object> effective = new LinkedHashMap<>();
    private final Map<String, String> sources = new LinkedHashMap<>();

    public AiSettingsService(JdbcTemplate jdbcTemplate,
                             ObjectMapper objectMapper,
                             AiRagProperties ragProperties,
                             AiToolProperties toolProperties,
                             AiProviderProperties providerProperties,
                             AiSecurityProperties securityProperties) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
        registerSettings(ragProperties, toolProperties, providerProperties, securityProperties);
        defaults.putAll(effective);
    }

    // ------------------------------------------------------------------
    // Startup: apply persisted overrides
    // ------------------------------------------------------------------

    @EventListener(ApplicationReadyEvent.class)
    public void loadPersistedOverrides() {
        List<Map<String, Object>> rows = jdbcTemplate.query(
                "SELECT setting_key, value_json FROM ai_system_setting",
                (resultSet, rowNumber) -> Map.<String, Object>of(
                        "key", resultSet.getString("setting_key"),
                        "value", resultSet.getString("value_json")));
        for (Map<String, Object> row : rows) {
            String key = (String) row.get("key");
            Definition definition = registry.get(key);
            if (definition == null) {
                continue;
            }
            try {
                Object value = objectMapper.readValue((String) row.get("value"), Object.class);
                Object coerced = coerce(definition, value);
                definition.applier().accept(coerced);
                effective.put(key, coerced);
                sources.put(key, "DB");
            } catch (Exception exception) {
                log.warn("Ignoring invalid AI setting override '{}': {}", key, exception.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------
    // Read
    // ------------------------------------------------------------------

    public SettingsView effectiveView() {
        List<EffectiveSetting> settings = registry.values().stream()
                .map(definition -> new EffectiveSetting(
                        definition.key(),
                        definition.group(),
                        definition.label(),
                        definition.type(),
                        effective.get(definition.key()),
                        sources.get(definition.key()),
                        definition.restartRequired(),
                        definition.min(),
                        definition.max(),
                        definition.allowed()))
                .toList();
        List<String> groups = registry.values().stream()
                .map(Definition::group)
                .distinct()
                .toList();
        List<String> restartRecommended = settings.stream()
                .filter(setting -> "DB".equals(setting.source()) && setting.restartRequired())
                .map(EffectiveSetting::key)
                .toList();
        return new SettingsView(settings, groups, restartRecommended);
    }

    public List<AuditEntry> audit(int requestedLimit) {
        int limit = Math.max(1, Math.min(requestedLimit <= 0 ? 50 : requestedLimit, 200));
        return jdbcTemplate.query("""
                SELECT setting_key, old_value, new_value, changed_by, changed_at
                FROM ai_settings_audit
                ORDER BY changed_at DESC
                LIMIT ?
                """,
                (resultSet, rowNumber) -> new AuditEntry(
                        resultSet.getString("setting_key"),
                        resultSet.getString("old_value"),
                        resultSet.getString("new_value"),
                        resultSet.getString("changed_by"),
                        resultSet.getObject("changed_at", OffsetDateTime.class)),
                limit);
    }

    public Map<String, Object> backup() {
        List<Map<String, Object>> rows = jdbcTemplate.query(
                "SELECT setting_key, value_json FROM ai_system_setting",
                (resultSet, rowNumber) -> Map.<String, Object>of(
                        "key", resultSet.getString("setting_key"),
                        "value", resultSet.getString("value_json")));
        Map<String, Object> values = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            try {
                values.put((String) row.get("key"),
                        objectMapper.readValue((String) row.get("value"), Object.class));
            } catch (Exception exception) {
                log.warn("Skipping unreadable AI setting during backup: {}", row.get("key"));
            }
        }
        Map<String, Object> backup = new LinkedHashMap<>();
        backup.put("version", 1);
        backup.put("exportedAt", OffsetDateTime.now().toString());
        backup.put("values", values);
        return backup;
    }

    // ------------------------------------------------------------------
    // Write
    // ------------------------------------------------------------------

    public List<String> validateOnly(Map<String, Object> patch) {
        List<String> errors = new ArrayList<>();
        if (patch == null || patch.isEmpty()) {
            errors.add("No values were provided.");
            return errors;
        }
        for (Map.Entry<String, Object> entry : patch.entrySet()) {
            Definition definition = registry.get(entry.getKey());
            if (definition == null) {
                errors.add("Unknown setting: " + entry.getKey());
                continue;
            }
            try {
                coerce(definition, entry.getValue());
            } catch (Exception exception) {
                errors.add(entry.getKey() + ": " + exception.getMessage());
            }
        }
        return errors;
    }

    @Transactional(timeout = 15)
    public ApplyResult update(Map<String, Object> patch, Authentication authentication) {
        List<String> errors = validateOnly(patch);
        if (!errors.isEmpty()) {
            throw new InvalidRequestException("Invalid AI settings: " + String.join("; ", errors));
        }

        String actor = actor(authentication);
        List<String> applied = new ArrayList<>();
        List<String> restartRecommended = new ArrayList<>();

        for (Map.Entry<String, Object> entry : patch.entrySet()) {
            Definition definition = registry.get(entry.getKey());
            Object newValue = coerce(definition, entry.getValue());
            Object oldValue = effective.get(definition.key());
            definition.applier().accept(newValue);
            effective.put(definition.key(), newValue);
            sources.put(definition.key(), "DB");
            upsert(definition.key(), newValue, actor);
            audit(definition.key(), oldValue, newValue, actor);
            applied.add(definition.key());
            if (definition.restartRequired()) {
                restartRecommended.add(definition.key());
            }
        }

        return new ApplyResult(applied, restartRecommended);
    }

    @Transactional(timeout = 15)
    public ApplyResult restore(Map<String, Object> body, Authentication authentication) {
        Map<String, Object> values = extractValues(body);
        List<String> errors = validateOnly(values);
        if (!errors.isEmpty()) {
            throw new InvalidRequestException("Invalid AI settings backup: " + String.join("; ", errors));
        }

        String actor = actor(authentication);
        jdbcTemplate.update("DELETE FROM ai_system_setting");

        List<String> applied = new ArrayList<>();
        List<String> restartRecommended = new ArrayList<>();

        for (Map.Entry<String, Definition> entry : registry.entrySet()) {
            Definition definition = entry.getValue();
            Object target = values.containsKey(entry.getKey())
                    ? coerce(definition, values.get(entry.getKey()))
                    : definition.defaultValue();
            Object oldValue = effective.get(entry.getKey());

            definition.applier().accept(target);
            effective.put(entry.getKey(), target);
            sources.put(entry.getKey(), values.containsKey(entry.getKey()) ? "DB" : "DEFAULT");

            if (values.containsKey(entry.getKey())) {
                upsert(entry.getKey(), target, actor);
            }
            if (!Objects.equals(oldValue, target)) {
                audit(entry.getKey(), oldValue, target, actor);
                applied.add(entry.getKey());
                if (definition.restartRequired()) {
                    restartRecommended.add(entry.getKey());
                }
            }
        }

        return new ApplyResult(applied, restartRecommended);
    }

    @Transactional(timeout = 15)
    public ApplyResult reset(Authentication authentication) {
        String actor = actor(authentication);
        List<String> changed = new ArrayList<>();
        List<String> restartRecommended = new ArrayList<>();

        for (Map.Entry<String, Definition> entry : registry.entrySet()) {
            Definition definition = entry.getValue();
            Object target = definition.defaultValue();
            Object oldValue = effective.get(entry.getKey());
            definition.applier().accept(target);
            effective.put(entry.getKey(), target);
            sources.put(entry.getKey(), "DEFAULT");
            if (!Objects.equals(oldValue, target)) {
                audit(entry.getKey(), oldValue, target, actor);
                changed.add(entry.getKey());
                if (definition.restartRequired()) {
                    restartRecommended.add(entry.getKey());
                }
            }
        }

        jdbcTemplate.update("DELETE FROM ai_system_setting");
        return new ApplyResult(changed, restartRecommended);
    }

    // ------------------------------------------------------------------
    // Registry
    // ------------------------------------------------------------------

    private void registerSettings(AiRagProperties rag,
                                  AiToolProperties tools,
                                  AiProviderProperties provider,
                                  AiSecurityProperties security) {
        registerInt("ai.rag.chunk-size", "RAG", "Chunk size (characters)",
                200, 10_000, false, rag::getChunkSize, rag::setChunkSize);
        registerInt("ai.rag.chunk-overlap", "RAG", "Chunk overlap (characters)",
                0, 5_000, false, rag::getChunkOverlap, rag::setChunkOverlap);
        registerInt("ai.rag.top-k", "RAG", "Default retrieved chunks",
                1, 32, false, rag::getTopK, rag::setTopK);
        registerInt("ai.rag.max-top-k", "RAG", "Maximum retrieved chunks",
                1, 64, false, rag::getMaxTopK, rag::setMaxTopK);
        registerInt("ai.rag.max-chunks-per-document", "RAG", "Maximum chunks per document",
                1, 5_000, false, rag::getMaxChunksPerDocument, rag::setMaxChunksPerDocument);
        registerLong("ai.rag.max-upload-bytes", "RAG", "Maximum upload size (bytes)",
                1_048_576L, 104_857_600L, false, rag::getMaxUploadBytes, rag::setMaxUploadBytes);

        registerInt("ai.tools.default-rows", "Tools", "Default query row limit",
                1, 500, false, tools::getDefaultRows, tools::setDefaultRows);
        registerInt("ai.tools.max-rows", "Tools", "Maximum query row limit",
                1, 1_000, false, tools::getMaxRows, tools::setMaxRows);
        registerBoolean("ai.tools.allow-all-entities", "Tools", "Expose every JPA entity (development)",
                true, tools::isAllowAllEntities, tools::setAllowAllEntities);

        registerInt("ai.provider.connect-timeout-ms", "Provider", "Connect timeout (ms)",
                1_000, 60_000, true, provider::getConnectTimeoutMs, provider::setConnectTimeoutMs);
        registerInt("ai.provider.read-timeout-ms", "Provider", "Read timeout (ms)",
                1_000, 300_000, true, provider::getReadTimeoutMs, provider::setReadTimeoutMs);
        registerBoolean("ai.provider.health-enabled", "Provider", "Provider health monitoring",
                false, provider::isHealthEnabled, provider::setHealthEnabled);
        registerInt("ai.provider.health-timeout-ms", "Provider", "Health ping timeout (ms)",
                1_000, 60_000, true, provider::getHealthTimeoutMs, provider::setHealthTimeoutMs);

        registerBoolean("ai.security.redact-pii", "Security", "Redact PII before sending to the model",
                false, security::isRedactPii, security::setRedactPii);
        registerInt("ai.security.daily-request-limit", "Security", "Daily AI requests per user (0 = unlimited)",
                0, 100_000, false, security::getDailyRequestLimit, security::setDailyRequestLimit);
        registerLong("ai.security.daily-token-limit", "Security",
                "Daily estimated token budget per user (0 = unlimited)",
                0L, 50_000_000L, false, security::getDailyTokenLimit, security::setDailyTokenLimit);
    }

    private void registerInt(String key, String group, String label, int min, int max,
                             boolean restart, IntSupplier getter, IntConsumer setter) {
        int value = getter.getAsInt();
        register(key, group, label, "integer", value, (double) min, (double) max, null, restart,
                applied -> setter.accept(((Number) applied).intValue()));
    }

    private void registerLong(String key, String group, String label, long min, long max,
                              boolean restart, LongSupplier getter, LongConsumer setter) {
        long value = getter.getAsLong();
        register(key, group, label, "long", value, (double) min, (double) max, null, restart,
                applied -> setter.accept(((Number) applied).longValue()));
    }

    private void registerBoolean(String key, String group, String label, boolean restart,
                                 BooleanSupplier getter, Consumer<Boolean> setter) {
        boolean value = getter.getAsBoolean();
        register(key, group, label, "boolean", value, null, null, null, restart,
                applied -> setter.accept((Boolean) applied));
    }

    private void register(String key, String group, String label, String type, Object defaultValue,
                          Double min, Double max, List<String> allowed, boolean restart,
                          Consumer<Object> applier) {
        Definition definition = new Definition(key, group, label, type, defaultValue,
                min, max, allowed, restart, applier);
        registry.put(key, definition);
        effective.put(key, defaultValue);
        sources.put(key, "DEFAULT");
    }

    // ------------------------------------------------------------------
    // Validation / persistence helpers
    // ------------------------------------------------------------------

    private Object coerce(Definition definition, Object raw) {
        if (raw == null) {
            throw new IllegalArgumentException("A value is required.");
        }
        return switch (definition.type()) {
            case "integer" -> {
                int value = number(raw).intValue();
                checkRange(definition, value);
                yield value;
            }
            case "long" -> {
                long value = number(raw).longValue();
                checkRange(definition, value);
                yield value;
            }
            case "boolean" -> {
                if (raw instanceof Boolean bool) {
                    yield bool;
                }
                String text = String.valueOf(raw).trim().toLowerCase();
                if ("true".equals(text)) {
                    yield true;
                }
                if ("false".equals(text)) {
                    yield false;
                }
                throw new IllegalArgumentException("Expected true or false.");
            }
            default -> String.valueOf(raw);
        };
    }

    private BigDecimal number(Object raw) {
        if (raw instanceof Number number) {
            return new BigDecimal(number.toString());
        }
        try {
            return new BigDecimal(String.valueOf(raw).trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Expected a number.");
        }
    }

    private void checkRange(Definition definition, double value) {
        if (definition.min() != null && value < definition.min()) {
            throw new IllegalArgumentException("Must be at least " + definition.min().longValue() + ".");
        }
        if (definition.max() != null && value > definition.max()) {
            throw new IllegalArgumentException("Must be at most " + definition.max().longValue() + ".");
        }
    }

    private void upsert(String key, Object value, String actor) {
        try {
            jdbcTemplate.update("""
                    INSERT INTO ai_system_setting (setting_key, value_json, updated_by, updated_at)
                    VALUES (?, ?, ?, CURRENT_TIMESTAMP)
                    ON CONFLICT (setting_key) DO UPDATE SET
                        value_json = EXCLUDED.value_json,
                        updated_by = EXCLUDED.updated_by,
                        updated_at = CURRENT_TIMESTAMP
                    """,
                    key, objectMapper.writeValueAsString(value), actor);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not persist AI setting " + key, exception);
        }
    }

    private void audit(String key, Object oldValue, Object newValue, String actor) {
        jdbcTemplate.update("""
                INSERT INTO ai_settings_audit (setting_key, old_value, new_value, changed_by)
                VALUES (?, ?, ?, ?)
                """,
                key,
                jsonOrNull(oldValue),
                jsonOrNull(newValue),
                actor);
    }

    private String jsonOrNull(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            return String.valueOf(value);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> extractValues(Map<String, Object> body) {
        if (body == null) {
            throw new InvalidRequestException("A backup payload is required.");
        }
        Object values = body.get("values");
        if (values instanceof Map<?, ?> map) {
            Map<String, Object> result = new LinkedHashMap<>();
            map.forEach((key, value) -> result.put(String.valueOf(key), value));
            return result;
        }
        return body;
    }

    private String actor(Authentication authentication) {
        if (authentication != null && authentication.getName() != null) {
            return authentication.getName();
        }
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        return current == null || current.getName() == null ? "system" : current.getName();
    }

    private record Definition(String key, String group, String label, String type,
                              Object defaultValue, Double min, Double max, List<String> allowed,
                              boolean restartRequired, Consumer<Object> applier) {}

    public record EffectiveSetting(String key, String group, String label, String type,
                                   Object value, String source, boolean restartRequired,
                                   Double min, Double max, List<String> allowedValues) {}

    public record SettingsView(List<EffectiveSetting> settings, List<String> groups,
                               List<String> restartRecommended) {}

    public record ApplyResult(List<String> applied, List<String> restartRecommended) {}

    public record AuditEntry(String key, String oldValue, String newValue,
                             String changedBy, OffsetDateTime changedAt) {}
}
