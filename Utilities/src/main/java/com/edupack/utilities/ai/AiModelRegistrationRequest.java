package com.edupack.utilities.ai;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiModelRegistrationRequest(
        @NotBlank @Size(max = 120) String id,
        @NotBlank @Size(max = 120) String name,
        @Min(1) @Max(2000000) int contextWindow,
        boolean supportsChat,
        boolean supportsEmbedding,
        boolean supportsVision,
        boolean supportsTools,
        boolean supportsReasoning
) {}
