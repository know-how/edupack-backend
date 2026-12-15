package com.edupack.utilities.ai.tools;

import java.util.List;

/**
 * Describes one tool the model is allowed to call. All tools are read-only;
 * the {@code category} distinguishes system-metadata tools from data tools.
 */
public record AiToolDefinition(
        String name,
        String description,
        String category,
        List<Parameter> parameters
) {

    public record Parameter(
            String name,
            String type,
            String description,
            boolean required
    ) {}
}
