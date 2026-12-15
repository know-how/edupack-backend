package com.edupack.utilities.ai;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

/** Partial update of AI runtime settings. */
public record AiSettingsUpdateRequest(
        @NotNull Map<String, Object> values
) {}
