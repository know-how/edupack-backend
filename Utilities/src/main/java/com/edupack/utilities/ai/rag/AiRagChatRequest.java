package com.edupack.utilities.ai.rag;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Ask a grounded question over the document corpus. */
public record AiRagChatRequest(
        @NotBlank @Size(max = 4000) String question,
        String module,
        @Min(1) @Max(50) Integer limit
) {}
