package com.edupack.procurement.services.commands;

public record EgpSettingsCommand(
        Boolean enabled,
        Boolean simulationMode,
        String environment,
        String baseUrl,
        String apiKey,
        String entityCode,
        String entityName,
        String publishPath,
        String defaultCurrency,
        String defaultCategory,
        Integer timeoutSeconds) {
}
