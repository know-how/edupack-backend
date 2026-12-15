package com.edupack.utilities.ai.tools;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;

/** A single read-only tool invocation requested directly (not via chat). */
public record AiToolRequest(
        @NotBlank @Size(max = 64) String tool,
        Map<String, Object> arguments
) {
    public Map<String, Object> args() {
        return arguments == null ? Map.of() : arguments;
    }
}
