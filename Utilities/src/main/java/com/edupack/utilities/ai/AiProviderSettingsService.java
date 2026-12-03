package com.edupack.utilities.ai;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.List;

@Service
public class AiProviderSettingsService {

    private static final String SELECT_SETTINGS = """
            SELECT provider_name, base_url, chat_model, embedding_model
            FROM ai_provider_settings
            WHERE id = 1
            """;

    private final JdbcTemplate jdbcTemplate;
    private volatile ProviderSettings settings;

    public AiProviderSettingsService(JdbcTemplate jdbcTemplate, AiProviderProperties defaults) {
        this.jdbcTemplate = jdbcTemplate;
        this.settings = new ProviderSettings(
                defaults.getName(),
                defaults.getBaseUrl(),
                defaults.getChatModel(),
                defaults.getEmbeddingModel()
        );
    }

    @EventListener(ApplicationReadyEvent.class)
    public void loadPersistedSettings() {
        List<ProviderSettings> storedSettings = jdbcTemplate.query(
                SELECT_SETTINGS,
                (resultSet, rowNumber) -> new ProviderSettings(
                        resultSet.getString("provider_name"),
                        resultSet.getString("base_url"),
                        resultSet.getString("chat_model"),
                        resultSet.getString("embedding_model")
                )
        );
        if (!storedSettings.isEmpty()) {
            settings = storedSettings.getFirst();
        }
    }

    public ProviderSettings getSettings() {
        return settings;
    }

    public synchronized ProviderSettings update(AiProviderSettingsRequest request) {
        validateBaseUrl(request.baseUrl());
        ProviderSettings updated = new ProviderSettings(
                request.name().trim(),
                request.baseUrl().trim().replaceAll("/+$", ""),
                request.chatModel().trim(),
                request.embeddingModel().trim()
        );
        jdbcTemplate.update("""
                INSERT INTO ai_provider_settings (id, provider_name, base_url, chat_model, embedding_model, updated_at)
                VALUES (1, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                ON CONFLICT (id) DO UPDATE SET
                    provider_name = EXCLUDED.provider_name,
                    base_url = EXCLUDED.base_url,
                    chat_model = EXCLUDED.chat_model,
                    embedding_model = EXCLUDED.embedding_model,
                    updated_at = CURRENT_TIMESTAMP
                """,
                updated.name(),
                updated.baseUrl(),
                updated.chatModel(),
                updated.embeddingModel()
        );
        settings = updated;
        return updated;
    }

    private void validateBaseUrl(String baseUrl) {
        URI uri;
        try {
            uri = URI.create(baseUrl.trim());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("AI provider URL is invalid.");
        }

        String scheme = uri.getScheme();
        if (uri.getHost() == null ||
                (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) ||
                uri.getUserInfo() != null ||
                uri.getQuery() != null ||
                uri.getFragment() != null) {
            throw new IllegalArgumentException("AI provider URL must be an HTTP(S) base URL without credentials, query, or fragment.");
        }
    }

    public record ProviderSettings(
            String name,
            String baseUrl,
            String chatModel,
            String embeddingModel
    ) {}
}
