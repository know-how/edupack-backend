package com.edupack.utilities.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Bind a task type to a specific provider/model. */
public record AiTaskMappingRequest(
        @NotBlank @Size(max = 64) String providerId,
        @NotBlank @Size(max = 120) String modelId
) {}
