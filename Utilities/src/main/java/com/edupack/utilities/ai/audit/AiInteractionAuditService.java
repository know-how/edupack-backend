package com.edupack.utilities.ai.audit;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Governance trail for AI interactions.
 *
 * <p>Records what was asked, which provider/model/tools were used, citations,
 * confidence, latency and outcome. Recording never breaks the caller: any
 * persistence failure is logged and swallowed.
 */
@Service
@Slf4j
public class AiInteractionAuditService {

    private static final int MAX_QUESTION = 4000;
    private static final int MAX_ANSWER = 8000;
    private static final int MAX_ARGUMENTS = 4000;
    private static final int MAX_ERROR = 2000;

    private final JdbcTemplate jdbcTemplate;

    public AiInteractionAuditService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record Interaction(
            String type,
            String actor,
            String question,
            String answer,
            String provider,
            String model,
            String toolName,
            String toolArguments,
            Integer citations,
            Double confidence,
            long latencyMs,
            boolean success,
            String error
    ) {}

    public void record(Interaction interaction) {
        try {
            jdbcTemplate.update("""
                    INSERT INTO ai_interaction_audit
                        (interaction_type, actor, question, answer, provider, model, tool_name,
                         tool_arguments, citations, confidence, latency_ms, success, error_message)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    interaction.type(),
                    truncate(interaction.actor(), 255),
                    truncate(interaction.question(), MAX_QUESTION),
                    truncate(interaction.answer(), MAX_ANSWER),
                    truncate(interaction.provider(), 120),
                    truncate(interaction.model(), 160),
                    truncate(interaction.toolName(), 64),
                    truncate(interaction.toolArguments(), MAX_ARGUMENTS),
                    interaction.citations(),
                    interaction.confidence(),
                    (int) Math.min(Integer.MAX_VALUE, Math.max(0, interaction.latencyMs())),
                    interaction.success(),
                    truncate(interaction.error(), MAX_ERROR));
        } catch (Exception exception) {
            log.warn("Could not record AI interaction audit: {}", exception.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Admin queries
    // ------------------------------------------------------------------

    public List<InteractionEntry> list(String type, String actor, Boolean success, int requestedLimit) {
        int limit = Math.max(1, Math.min(requestedLimit <= 0 ? 50 : requestedLimit, 200));
        StringBuilder sql = new StringBuilder("""
                SELECT id, interaction_type, actor, question, answer, provider, model, tool_name,
                       tool_arguments, citations, confidence, latency_ms, success, error_message, created_at
                FROM ai_interaction_audit
                WHERE 1 = 1
                """);
        List<Object> parameters = new ArrayList<>();
        if (type != null && !type.isBlank()) {
            sql.append(" AND interaction_type = ?");
            parameters.add(type.trim().toUpperCase());
        }
        if (actor != null && !actor.isBlank()) {
            sql.append(" AND actor = ?");
            parameters.add(actor.trim());
        }
        if (success != null) {
            sql.append(" AND success = ?");
            parameters.add(success);
        }
        sql.append(" ORDER BY created_at DESC LIMIT ?");
        parameters.add(limit);

        return jdbcTemplate.query(sql.toString(),
                (resultSet, rowNumber) -> new InteractionEntry(
                        resultSet.getLong("id"),
                        resultSet.getString("interaction_type"),
                        resultSet.getString("actor"),
                        resultSet.getString("question"),
                        resultSet.getString("answer"),
                        resultSet.getString("provider"),
                        resultSet.getString("model"),
                        resultSet.getString("tool_name"),
                        resultSet.getString("tool_arguments"),
                        resultSet.getObject("citations", Integer.class),
                        resultSet.getObject("confidence", Double.class),
                        resultSet.getObject("latency_ms", Integer.class),
                        resultSet.getBoolean("success"),
                        resultSet.getString("error_message"),
                        resultSet.getObject("created_at", OffsetDateTime.class)),
                parameters.toArray());
    }

    public InteractionStats stats(int requestedDays) {
        int days = Math.max(1, Math.min(requestedDays <= 0 ? 7 : requestedDays, 90));

        TotalRow totals = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) AS total,
                       COALESCE(SUM(CASE WHEN success THEN 1 ELSE 0 END), 0) AS successes,
                       AVG(latency_ms) AS avg_latency,
                       COUNT(CASE WHEN created_at >= CURRENT_TIMESTAMP - INTERVAL '24 hours' THEN 1 END) AS last_24h
                FROM ai_interaction_audit
                WHERE created_at >= CURRENT_TIMESTAMP - make_interval(days => ?)
                """,
                (resultSet, rowNumber) -> new TotalRow(
                        resultSet.getLong("total"),
                        resultSet.getLong("successes"),
                        resultSet.getObject("avg_latency", Double.class),
                        resultSet.getLong("last_24h")),
                days);

        List<TypeStat> byType = jdbcTemplate.query("""
                SELECT interaction_type,
                       COUNT(*) AS total,
                       COALESCE(SUM(CASE WHEN success THEN 1 ELSE 0 END), 0) AS successes,
                       AVG(latency_ms) AS avg_latency
                FROM ai_interaction_audit
                WHERE created_at >= CURRENT_TIMESTAMP - make_interval(days => ?)
                GROUP BY interaction_type
                ORDER BY total DESC
                """,
                (resultSet, rowNumber) -> new TypeStat(
                        resultSet.getString("interaction_type"),
                        resultSet.getLong("total"),
                        resultSet.getLong("successes"),
                        resultSet.getObject("avg_latency", Double.class)),
                days);

        List<ModelStat> byModel = jdbcTemplate.query("""
                SELECT COALESCE(provider, '—') AS provider, COALESCE(model, '—') AS model, COUNT(*) AS total
                FROM ai_interaction_audit
                WHERE created_at >= CURRENT_TIMESTAMP - make_interval(days => ?)
                GROUP BY provider, model
                ORDER BY total DESC
                LIMIT 10
                """,
                (resultSet, rowNumber) -> new ModelStat(
                        resultSet.getString("provider"),
                        resultSet.getString("model"),
                        resultSet.getLong("total")),
                days);

        long total = totals == null ? 0 : totals.total();
        long successes = totals == null ? 0 : totals.successes();
        double successRate = total == 0 ? 0.0 : (double) successes / total;
        Double avgLatency = totals == null ? null : totals.avgLatency();
        long last24h = totals == null ? 0 : totals.last24h();

        return new InteractionStats(total, successes, successRate, avgLatency, last24h, byType, byModel);
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }

    private record TotalRow(long total, long successes, Double avgLatency, long last24h) {}

    public record InteractionEntry(long id, String type, String actor, String question, String answer,
                                   String provider, String model, String toolName, String toolArguments,
                                   Integer citations, Double confidence, Integer latencyMs,
                                   boolean success, String error, OffsetDateTime createdAt) {}

    public record TypeStat(String type, long total, long successes,
                           Double avgLatencyMs) {
        public double successRate() {
            return total == 0 ? 0.0 : (double) successes / total;
        }
    }

    public record ModelStat(String provider, String model, long total) {}

    public record InteractionStats(long total, long successes, double successRate,
                                   Double avgLatencyMs, long last24h,
                                   List<TypeStat> byType, List<ModelStat> byModel) {}
}
