package com.edupack.utilities.ai;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AiProviderClient {

    private final AiProviderProperties properties;
    private final AiProviderSettingsService settingsService;
    private final AiModelManagementService modelManagementService;
    private final RestTemplate restTemplate;

    public AiProviderClient(
            AiProviderProperties properties,
            AiProviderSettingsService settingsService,
            AiModelManagementService modelManagementService,
            RestTemplateBuilder restTemplateBuilder
    ) {
        this.properties = properties;
        this.settingsService = settingsService;
        this.modelManagementService = modelManagementService;
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofMillis(properties.getConnectTimeoutMs()))
                .setReadTimeout(Duration.ofMillis(properties.getReadTimeoutMs()))
                .build();
    }

    public List<Double> createEmbedding(String text) {
        AiProviderSettingsService.ProviderSettings settings = settingsService.getSettings();
        AiModelManagementService.ResolvedModel resolved = modelManagementService.resolveTask("EMBEDDING");
        String model = resolved != null ? resolved.modelId() : settings.embeddingModel();
        String baseUrl = resolved != null ? resolved.baseUrl() : settings.baseUrl();
        JsonNode response = post(baseUrl, "/embeddings", Map.of(
                "model", model,
                "input", text
        ));
        JsonNode embedding = response.path("data").path(0).path("embedding");
        if (!embedding.isArray() || embedding.isEmpty()) {
            throw new AiProviderException("AI provider returned no embedding.");
        }

        List<Double> values = new ArrayList<>(embedding.size());
        for (JsonNode value : embedding) {
            if (!value.isNumber() || !Double.isFinite(value.doubleValue())) {
                throw new AiProviderException("AI provider returned an invalid embedding.");
            }
            values.add(value.doubleValue());
        }
        return values;
    }

    public String complete(String systemPrompt, String userPrompt) {
        AiProviderSettingsService.ProviderSettings settings = settingsService.getSettings();
        AiModelManagementService.ResolvedModel resolved = modelManagementService.resolveTask("CHAT");
        String model = resolved != null ? resolved.modelId() : settings.chatModel();
        String baseUrl = resolved != null ? resolved.baseUrl() : settings.baseUrl();
        JsonNode response = post(baseUrl, "/chat/completions", Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        ));
        JsonNode content = response.path("choices").path(0).path("message").path("content");
        if (!content.isTextual() || content.asText().isBlank()) {
            throw new AiProviderException("AI provider returned an empty response.");
        }
        return content.asText();
    }

    public ProviderStatus status() {
        AiProviderSettingsService.ProviderSettings settings = settingsService.getSettings();
        return new ProviderStatus(
                settings.name(),
                settings.baseUrl(),
                settings.chatModel(),
                settings.embeddingModel(),
                properties.getApiKey() != null && !properties.getApiKey().isBlank()
        );
    }

    private JsonNode post(String baseUrl, String path, Map<String, Object> body) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new AiProviderException("AI provider base URL is not configured.");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (properties.getApiKey() != null && !properties.getApiKey().isBlank()) {
            headers.setBearerAuth(properties.getApiKey());
        }
        try {
            JsonNode response = restTemplate.postForObject(
                    baseUrl.replaceAll("/+$", "") + path,
                    new HttpEntity<>(body, headers),
                    JsonNode.class
            );
            if (response == null) {
                throw new AiProviderException("AI provider returned an empty response.");
            }
            return response;
        } catch (HttpStatusCodeException exception) {
            HttpStatusCode status = exception.getStatusCode();
            throw new AiProviderException("AI provider returned HTTP " + status.value() + ".", exception);
        } catch (AiProviderException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new AiProviderException("Unable to reach the configured AI provider.", exception);
        }
    }

    public record ProviderStatus(
            String provider,
            String baseUrl,
            String chatModel,
            String embeddingModel,
            boolean apiKeyConfigured
    ) {}
}
