package com.edupack.utilities.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiIndexRequest(
        @NotBlank @Size(max = 200) String id,
        @NotBlank @Size(max = 20000) String text
) {}
