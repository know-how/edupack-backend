package com.edupack.utilities.ai.tools;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Ask a natural-language question; the assistant may call read-only tools. */
public record AiToolChatRequest(
        @NotBlank @Size(max = 4000) String message
) {}
