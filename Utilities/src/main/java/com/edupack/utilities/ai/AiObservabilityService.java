package com.edupack.utilities.ai;

import com.edupack.utilities.ai.audit.AiInteractionAuditService;
import com.edupack.utilities.ai.rag.AiRagProperties;
import com.edupack.utilities.ai.tools.AiToolProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Aggregate AI health: provider configuration, corpus size, routing state,
 * recent interaction success and provider health.
 */
@Service
@RequiredArgsConstructor
public class AiObservabilityService {

    private final AiProviderClient providerClient;
    private final AiModelManagementService modelManagement;
    private final AiInteractionAuditService auditService;
    private final AiRagProperties ragProperties;
    private final AiToolProperties toolProperties;
    private final JdbcTemplate jdbcTemplate;

    public record HealthView(
            String status,
            String provider,
            String baseUrl,
            String chatModel,
            String embeddingModel,
            boolean apiKeyConfigured,
            boolean taskRoutingConfigured,
            boolean ragEnabled,
            boolean toolsEnabled,
            long documents,
            long chunks,
            long interactions24h,
            double successRate,
            List<AiModelManagementService.HealthSummary> providers
    ) {}

    public HealthView health() {
        AiProviderClient.ProviderStatus status = providerClient.status();
        long documents = count("SELECT COUNT(*) FROM ai_document WHERE deleted = FALSE");
        long chunks = count("SELECT COUNT(*) FROM ai_document_chunk WHERE deleted = FALSE");
        AiInteractionAuditService.InteractionStats stats;
        try {
            stats = auditService.stats(1);
        } catch (Exception exception) {
            stats = new AiInteractionAuditService.InteractionStats(
                    0, 0, 0.0, null, 0, List.of(), List.of());
        }
        boolean taskRouting = modelManagement.resolveTask("CHAT") != null;

        boolean configured = status.baseUrl() != null && !status.baseUrl().isBlank();
        String overall = configured ? "UP" : "DEGRADED";

        return new HealthView(
                overall,
                status.provider(),
                status.baseUrl(),
                status.chatModel(),
                status.embeddingModel(),
                status.apiKeyConfigured(),
                taskRouting,
                ragProperties.isEnabled(),
                toolProperties.isEnabled(),
                documents,
                chunks,
                stats.last24h(),
                stats.successRate(),
                modelManagement.healthSummaries());
    }

    private long count(String sql) {
        try {
            Long value = jdbcTemplate.queryForObject(sql, Long.class);
            return value == null ? 0 : value;
        } catch (Exception exception) {
            return 0;
        }
    }
}
