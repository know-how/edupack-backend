package com.edupack.utilities.ai.tools;

import java.util.List;

/** Result of a read-only tool invocation. */
public record AiToolResult(
        String tool,
        boolean success,
        Object data,
        List<String> notes
) {
    public static AiToolResult ok(String tool, Object data) {
        return new AiToolResult(tool, true, data, List.of());
    }

    public static AiToolResult ok(String tool, Object data, List<String> notes) {
        return new AiToolResult(tool, true, data, notes == null ? List.of() : notes);
    }

    public static AiToolResult failed(String tool, String message) {
        return new AiToolResult(tool, false, null, List.of(message));
    }
}
