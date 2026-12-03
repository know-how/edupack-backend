package com.edupack.utilities.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiProviderSettingsRequest(
        @NotBlank @Size(max = 80) String name,
        @NotBlank @Size(max = 500) String baseUrl,
        @NotBlank @Size(max = 120) String chatModel,
        @NotBlank @Size(max = 120) String embeddingModel
) {}
