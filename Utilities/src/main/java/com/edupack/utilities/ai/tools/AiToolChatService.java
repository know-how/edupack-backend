package com.edupack.utilities.ai.tools;

import com.edupack.utilities.ai.AiProviderClient;
import com.edupack.utilities.ai.audit.AiInteractionAuditService;
import com.edupack.utilities.ai.security.AiPiiRedactor;
import com.edupack.utilities.ai.security.AiQuotaService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Natural-language assistant that answers questions by calling the read-only
 * tools in {@link AiToolService}.
 *
 * <p>The model never sees a database connection and never receives an
 * unfiltered prompt-to-query bridge: it may only request a named tool with
 * JSON arguments, and every call is resolved against the allow-list and the
 * caller's own authorities. This mirrors DocIntel's grounded-generation
 * approach: determine whether a tool is needed, execute it, then answer using
 * only the returned data.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiToolChatService {

    private static final int MAX_RESULT_CHARS = 12_000;

    private static final String DECISION_SYSTEM_PROMPT = """
            You are Edupack's read-only school-management assistant.
            You can call tools to inspect the system catalogue and to read records.
            All tools are read-only. Never invent data. If a tool result does not
            contain the answer, say so plainly.

            Respond with ONLY a single JSON object. Do not use markdown or code fences.
            Two valid shapes:
            1) {"tool":"<tool_name>","arguments":{...}}
            2) {"answer":"<final answer>"}

            Rules:
            - Call a tool when the question needs live data, a report, or system structure.
            - Use entity names exactly as they appear in the tool descriptions/catalogue.
            - For reports or totals, prefer aggregate_records.
            - For record lists, use query_records and request only needed fields.
            - Keep answers concise and professional.
            """;

    private static final String ANSWER_SYSTEM_PROMPT = """
            You are Edupack's read-only school-management assistant.
            Answer using ONLY the supplied tool result. Do not invent data.
            If the result is empty, say that no matching records were found.
            Respond with ONLY a JSON object: {"answer":"<answer>"}.
            """;

    private final AiProviderClient providerClient;
    private final AiToolService toolService;
    private final ObjectMapper objectMapper;
    private final AiInteractionAuditService auditService;
    private final AiQuotaService quotaService;
    private final AiPiiRedactor piiRedactor;

    public record ToolTrace(
            String tool,
            Map<String, Object> arguments,
            boolean success,
            String note
    ) {}

    public record ChatAnswer(
            String answer,
            String provider,
            String model,
            List<ToolTrace> toolCalls
    ) {}

    public ChatAnswer chat(String message, Authentication authentication) {
        quotaService.enforce(authentication);
        long startedAt = System.currentTimeMillis();
        try {
            ChatAnswer answer = doChat(message, authentication);
            auditService.record(new AiInteractionAuditService.Interaction(
                    "TOOL_CHAT",
                    actor(authentication),
                    message,
                    answer.answer(),
                    answer.provider(),
                    answer.model(),
                    toolNames(answer.toolCalls()),
                    toolArguments(answer.toolCalls()),
                    null,
                    null,
                    System.currentTimeMillis() - startedAt,
                    true,
                    null));
            return answer;
        } catch (RuntimeException exception) {
            auditService.record(new AiInteractionAuditService.Interaction(
                    "TOOL_CHAT",
                    actor(authentication),
                    message,
                    null, null, null, null, null, null, null,
                    System.currentTimeMillis() - startedAt,
                    false,
                    exception.getMessage()));
            throw exception;
        }
    }

    private ChatAnswer doChat(String message, Authentication authentication) {
        List<AiToolDefinition> tools = toolService.toolsFor(authentication);
        String systemPrompt = DECISION_SYSTEM_PROMPT + "\nAvailable tools:\n" + describeTools(tools);
        String safeMessage = piiRedactor.redact(message);

        String decision = providerClient.complete(systemPrompt, "Question: " + safeMessage);
        JsonNode decisionNode = parse(decision);

        AiProviderClient.ProviderStatus status = providerClient.status();
        List<ToolTrace> traces = new ArrayList<>();

        if (decisionNode != null && decisionNode.hasNonNull("tool")) {
            String tool = decisionNode.get("tool").asText();
            Map<String, Object> arguments = decisionNode.has("arguments") && decisionNode.get("arguments").isObject()
                    ? objectMapper.convertValue(decisionNode.get("arguments"), new TypeReference<Map<String, Object>>() {})
                    : Map.of();

            AiToolResult result;
            try {
                result = toolService.invoke(new AiToolRequest(tool, arguments), authentication);
            } catch (RuntimeException exception) {
                String note = exception.getMessage() == null ? "Tool invocation failed." : exception.getMessage();
                result = AiToolResult.failed(tool, note);
                log.warn("AI tool '{}' failed: {}", tool, note);
            }

            traces.add(new ToolTrace(
                    tool,
                    arguments,
                    result.success(),
                    result.notes().isEmpty() ? null : String.join("; ", result.notes())));

            String resultJson = result.success()
                    ? toJson(result.data())
                    : "{\"error\":\"" + escape(result.notes().isEmpty() ? "tool failed" : result.notes().get(0)) + "\"}";
            resultJson = piiRedactor.redact(resultJson);

            String finalPrompt = "Question: " + safeMessage
                    + "\n\nTool: " + tool
                    + "\nArguments: " + piiRedactor.redact(toJson(arguments))
                    + "\nTool result JSON (truncated):\n" + truncate(resultJson, MAX_RESULT_CHARS)
                    + "\n\nProduce the final answer.";

            String finalRaw = providerClient.complete(ANSWER_SYSTEM_PROMPT, finalPrompt);
            return new ChatAnswer(extractAnswer(finalRaw), status.provider(), status.chatModel(), traces);
        }

        String answer = decisionNode != null && decisionNode.hasNonNull("answer")
                ? decisionNode.get("answer").asText()
                : decision;
        return new ChatAnswer(answer, status.provider(), status.chatModel(), traces);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private String actor(Authentication authentication) {
        if (authentication != null && authentication.getName() != null) {
            return authentication.getName();
        }
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        return current == null || current.getName() == null ? "system" : current.getName();
    }

    private String toolNames(List<ToolTrace> traces) {
        return traces.stream()
                .map(ToolTrace::tool)
                .distinct()
                .reduce((left, right) -> left + "," + right)
                .orElse(null);
    }

    private String toolArguments(List<ToolTrace> traces) {
        if (traces.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(traces);
        } catch (Exception exception) {
            return null;
        }
    }

    private String describeTools(List<AiToolDefinition> tools) {
        StringBuilder builder = new StringBuilder();
        for (AiToolDefinition tool : tools) {
            builder.append("- ").append(tool.name()).append(" [").append(tool.category()).append("]: ")
                    .append(tool.description()).append('\n');
            for (AiToolDefinition.Parameter parameter : tool.parameters()) {
                builder.append("    * ").append(parameter.name())
                        .append(" (").append(parameter.type())
                        .append(parameter.required() ? ", required" : ", optional")
                        .append("): ").append(parameter.description()).append('\n');
            }
        }
        return builder.toString();
    }

    private JsonNode parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String cleaned = stripFences(raw.trim());
        try {
            return objectMapper.readTree(cleaned);
        } catch (Exception exception) {
            log.debug("AI tool decision was not valid JSON; treating as a direct answer.");
            return null;
        }
    }

    private String extractAnswer(String raw) {
        if (raw == null || raw.isBlank()) {
            return "I could not produce an answer.";
        }
        String cleaned = stripFences(raw.trim());
        try {
            JsonNode node = objectMapper.readTree(cleaned);
            if (node.hasNonNull("answer")) {
                return node.get("answer").asText();
            }
        } catch (Exception ignored) {
            // Fall through to the raw text.
        }
        return cleaned;
    }

    private String stripFences(String text) {
        String cleaned = text;
        if (cleaned.startsWith("```")) {
            int firstBreak = cleaned.indexOf('\n');
            cleaned = firstBreak >= 0 ? cleaned.substring(firstBreak + 1) : cleaned;
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.substring(0, cleaned.length() - 3);
            }
        }
        return cleaned.trim();
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            return String.valueOf(value);
        }
    }

    private String truncate(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max) + "…(truncated)";
    }

    private String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
