package com.edupack.procurement.services.dto;

public record EgpSettingsView(
        Long id,
        boolean enabled,
        boolean simulationMode,
        String environment,
        String baseUrl,
        String apiKey,
        boolean apiKeyConfigured,
        String entityCode,
        String entityName,
        String publishPath,
        String defaultCurrency,
        String defaultCategory,
        Integer timeoutSeconds) {
}
