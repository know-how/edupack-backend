package com.edupack.utilities.ai;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.List;

@Service
public class AiCatalogService {

    private final JdbcTemplate jdbcTemplate;

    public AiCatalogService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Provider> getProviders() {
        return jdbcTemplate.query("""
                SELECT provider_id, name, vendor, base_url, description
                FROM ai_providers
                ORDER BY name
                """,
                (resultSet, rowNumber) -> new Provider(
                        resultSet.getString("provider_id"),
                        resultSet.getString("name"),
                        resultSet.getString("vendor"),
                        resultSet.getString("base_url"),
                        resultSet.getString("description")
                )
        );
    }

    @Transactional(timeout = 15)
    public Provider createProvider(AiProviderRegistrationRequest request) {
        String id = request.id().trim();
        if (providerExists(id)) {
            throw new IllegalArgumentException("An AI provider with this ID already exists.");
        }
        validateBaseUrl(request.baseUrl());
        jdbcTemplate.update("""
                INSERT INTO ai_providers (provider_id, name, vendor, base_url, description)
                VALUES (?, ?, ?, ?, ?)
                """,
                id,
                request.name().trim(),
                normalized(request.vendor()),
                normalizeBaseUrl(request.baseUrl()),
                normalized(request.description())
        );
        return getProvider(id);
    }

    @Transactional(timeout = 15)
    public Provider updateProvider(String id, AiProviderRegistrationRequest request) {
        if (!id.equals(request.id().trim())) {
            throw new IllegalArgumentException("Provider ID cannot be changed.");
        }
        validateBaseUrl(request.baseUrl());
        int updated = jdbcTemplate.update("""
                UPDATE ai_providers
                SET name = ?, vendor = ?, base_url = ?, description = ?, updated_at = CURRENT_TIMESTAMP
                WHERE provider_id = ?
                """,
                request.name().trim(),
                normalized(request.vendor()),
                normalizeBaseUrl(request.baseUrl()),
                normalized(request.description()),
                id
        );
        if (updated == 0) {
            throw new IllegalArgumentException("AI provider was not found.");
        }
        return getProvider(id);
    }

    @Transactional(timeout = 15)
    public void deleteProvider(String id) {
        int deleted = jdbcTemplate.update("DELETE FROM ai_providers WHERE provider_id = ?", id);
        if (deleted == 0) {
            throw new IllegalArgumentException("AI provider was not found.");
        }
    }

    public List<Model> getModels(String providerId) {
        requireProvider(providerId);
        return jdbcTemplate.query("""
                SELECT model_id, display_name, context_window, supports_chat, supports_embedding,
                       supports_vision, supports_tools, supports_reasoning
                FROM ai_models
                WHERE provider_id = ?
                ORDER BY display_name
                """,
                (resultSet, rowNumber) -> new Model(
                        resultSet.getString("model_id"),
                        resultSet.getString("display_name"),
                        resultSet.getInt("context_window"),
                        resultSet.getBoolean("supports_chat"),
                        resultSet.getBoolean("supports_embedding"),
                        resultSet.getBoolean("supports_vision"),
                        resultSet.getBoolean("supports_tools"),
                        resultSet.getBoolean("supports_reasoning")
                ),
                providerId
        );
    }

    @Transactional(timeout = 15)
    public Model createModel(String providerId, AiModelRegistrationRequest request) {
        requireProvider(providerId);
        if (modelExists(providerId, request.id().trim())) {
            throw new IllegalArgumentException("A model with this ID already exists for the provider.");
        }
        insertModel(providerId, request);
        return getModel(providerId, request.id().trim());
    }

    @Transactional(timeout = 15)
    public Model updateModel(String providerId, String modelId, AiModelRegistrationRequest request) {
        if (!modelId.equals(request.id().trim())) {
            throw new IllegalArgumentException("Model ID cannot be changed.");
        }
        int updated = jdbcTemplate.update("""
                UPDATE ai_models
                SET display_name = ?, context_window = ?, supports_chat = ?, supports_embedding = ?,
                    supports_vision = ?, supports_tools = ?, supports_reasoning = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE provider_id = ? AND model_id = ?
                """,
                request.name().trim(),
                request.contextWindow(),
                request.supportsChat(),
                request.supportsEmbedding(),
                request.supportsVision(),
                request.supportsTools(),
                request.supportsReasoning(),
                providerId,
                modelId
        );
        if (updated == 0) {
            throw new IllegalArgumentException("AI model was not found.");
        }
        return getModel(providerId, modelId);
    }

    @Transactional(timeout = 15)
    public void deleteModel(String providerId, String modelId) {
        int deleted = jdbcTemplate.update(
                "DELETE FROM ai_models WHERE provider_id = ? AND model_id = ?",
                providerId,
                modelId
        );
        if (deleted == 0) {
            throw new IllegalArgumentException("AI model was not found.");
        }
    }

    private void insertModel(String providerId, AiModelRegistrationRequest request) {
        jdbcTemplate.update("""
                INSERT INTO ai_models (
                    provider_id, model_id, display_name, context_window, supports_chat, supports_embedding,
                    supports_vision, supports_tools, supports_reasoning
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                providerId,
                request.id().trim(),
                request.name().trim(),
                request.contextWindow(),
                request.supportsChat(),
                request.supportsEmbedding(),
                request.supportsVision(),
                request.supportsTools(),
                request.supportsReasoning()
        );
    }

    private Provider getProvider(String id) {
        return jdbcTemplate.queryForObject("""
                SELECT provider_id, name, vendor, base_url, description
                FROM ai_providers
                WHERE provider_id = ?
                """,
                (resultSet, rowNumber) -> new Provider(
                        resultSet.getString("provider_id"),
                        resultSet.getString("name"),
                        resultSet.getString("vendor"),
                        resultSet.getString("base_url"),
                        resultSet.getString("description")
                ),
                id
        );
    }

    private Model getModel(String providerId, String modelId) {
        return jdbcTemplate.queryForObject("""
                SELECT model_id, display_name, context_window, supports_chat, supports_embedding,
                       supports_vision, supports_tools, supports_reasoning
                FROM ai_models
                WHERE provider_id = ? AND model_id = ?
                """,
                (resultSet, rowNumber) -> new Model(
                        resultSet.getString("model_id"),
                        resultSet.getString("display_name"),
                        resultSet.getInt("context_window"),
                        resultSet.getBoolean("supports_chat"),
                        resultSet.getBoolean("supports_embedding"),
                        resultSet.getBoolean("supports_vision"),
                        resultSet.getBoolean("supports_tools"),
                        resultSet.getBoolean("supports_reasoning")
                ),
                providerId,
                modelId
        );
    }

    private void requireProvider(String id) {
        if (!providerExists(id)) {
            throw new IllegalArgumentException("AI provider was not found.");
        }
    }

    private boolean providerExists(String id) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ai_providers WHERE provider_id = ?",
                Integer.class,
                id
        );
        return count != null && count > 0;
    }

    private boolean modelExists(String providerId, String modelId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ai_models WHERE provider_id = ? AND model_id = ?",
                Integer.class,
                providerId,
                modelId
        );
        return count != null && count > 0;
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

    private String normalizeBaseUrl(String baseUrl) {
        return baseUrl.trim().replaceAll("/+$", "");
    }

    private String normalized(String value) {
        return value == null ? "" : value.trim();
    }

    public record Provider(String id, String name, String vendor, String baseUrl, String description) {}

    public record Model(
            String id,
            String name,
            int contextWindow,
            boolean supportsChat,
            boolean supportsEmbedding,
            boolean supportsVision,
            boolean supportsTools,
            boolean supportsReasoning
    ) {}
}
