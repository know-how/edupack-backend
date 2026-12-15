package com.edupack.utilities.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.List;

/**
 * Provider health monitoring.
 *
 * <p>Pings each provider's model endpoint, records latency/success and updates
 * the provider's connected flag. Runs on a schedule (default every 5 minutes)
 * and on demand from the admin API.
 */
@Service
@Slf4j
public class AiModelHealthService {

    private final JdbcTemplate jdbcTemplate;
    private final AiModelManagementService managementService;
    private final AiProviderProperties properties;
    private final RestTemplate restTemplate;

    public AiModelHealthService(JdbcTemplate jdbcTemplate,
                                AiModelManagementService managementService,
                                AiProviderProperties properties,
                                RestTemplateBuilder restTemplateBuilder) {
        this.jdbcTemplate = jdbcTemplate;
        this.managementService = managementService;
        this.properties = properties;
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofMillis(Math.max(1000, properties.getHealthTimeoutMs())))
                .setReadTimeout(Duration.ofMillis(Math.max(1000, properties.getHealthTimeoutMs())))
                .build();
    }

    @Scheduled(
            fixedDelayString = "${ai.health.interval-ms:300000}",
            initialDelayString = "${ai.health.initial-delay-ms:60000}")
    public void scheduledPing() {
        if (!properties.isHealthEnabled()) {
            return;
        }
        List<String> providerIds = jdbcTemplate.queryForList(
                "SELECT provider_id FROM ai_providers", String.class);
        for (String providerId : providerIds) {
            try {
                ping(providerId);
            } catch (Exception exception) {
                log.debug("AI health ping failed for provider '{}': {}", providerId, exception.getMessage());
            }
        }
    }

    public AiModelManagementService.HealthSummary ping(String providerId) {
        String baseUrl = jdbcTemplate.query(
                "SELECT base_url FROM ai_providers WHERE provider_id = ?",
                resultSet -> resultSet.next() ? resultSet.getString(1) : null,
                providerId);
        if (baseUrl == null) {
            throw new IllegalArgumentException("AI provider was not found.");
        }

        long startedAt = System.currentTimeMillis();
        boolean success = false;
        String errorMessage = null;
        try {
            HttpHeaders headers = new HttpHeaders();
            if (properties.getApiKey() != null && !properties.getApiKey().isBlank()) {
                headers.setBearerAuth(properties.getApiKey());
            }
            restTemplate.exchange(
                    baseUrl.replaceAll("/+$", "") + "/models",
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    String.class);
            success = true;
        } catch (HttpStatusCodeException exception) {
            errorMessage = "HTTP " + exception.getStatusCode().value();
        } catch (Exception exception) {
            errorMessage = exception.getMessage() == null
                    ? exception.getClass().getSimpleName() : exception.getMessage();
        }

        int latencyMs = (int) Math.min(Integer.MAX_VALUE, System.currentTimeMillis() - startedAt);
        managementService.recordHealth(providerId, null, success, latencyMs, errorMessage);
        return managementService.healthSummary(providerId);
    }
}
