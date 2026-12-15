package com.edupack.utilities.ai.tools;

import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Registry and dispatcher for read-only AI tools.
 *
 * <p>Tools are pure read operations. Data tools are only advertised to callers
 * who hold at least one read authority, and every data invocation is
 * permission-checked again by {@link AiQueryService} against the entity's
 * module.
 */
@Service
@RequiredArgsConstructor
public class AiToolService {

    private final AiEntityRegistry registry;
    private final AiSystemCatalogService catalogService;
    private final AiQueryService queryService;

    public List<AiToolDefinition> toolsFor(Authentication authentication) {
        List<AiToolDefinition> tools = new ArrayList<>();
        tools.add(listModulesTool());
        tools.add(describeEntityTool());
        if (registry.canReadAny(authentication)) {
            tools.add(queryTool());
            tools.add(aggregateTool());
        }
        return tools;
    }

    public AiToolResult invoke(AiToolRequest request, Authentication authentication) {
        String tool = request.tool() == null ? "" : request.tool().trim();
        Map<String, Object> args = request.args();

        return switch (tool) {
            case "list_modules" -> AiToolResult.ok(tool, catalogService.modules(authentication));
            case "describe_entity" -> AiToolResult.ok(
                    tool, catalogService.describe(required(args, "entity"), authentication));
            case "query_records" -> AiToolResult.ok(tool, queryService.query(
                    required(args, "entity"),
                    stringList(args, "fields"),
                    mapList(args, "filters"),
                    stringValue(args.get("sort")),
                    integerValue(args.get("limit")),
                    authentication));
            case "aggregate_records" -> AiToolResult.ok(tool, queryService.aggregate(
                    required(args, "entity"),
                    stringValue(args.get("groupBy")),
                    mapList(args, "metrics"),
                    mapList(args, "filters"),
                    integerValue(args.get("limit")),
                    authentication));
            default -> throw new InvalidRequestException("Unknown AI tool: " + tool);
        };
    }

    // ------------------------------------------------------------------
    // Tool definitions
    // ------------------------------------------------------------------

    private AiToolDefinition listModulesTool() {
        return new AiToolDefinition(
                "list_modules",
                "List the system modules exposed to the AI and whether this user can read each one.",
                "system",
                List.of());
    }

    private AiToolDefinition describeEntityTool() {
        return new AiToolDefinition(
                "describe_entity",
                "Describe one exposed entity: its module, fields, types and which fields are queryable.",
                "system",
                List.of(new AiToolDefinition.Parameter(
                        "entity", "string",
                        "Entity name from the system catalogue, e.g. employees or budgets.", true)));
    }

    private AiToolDefinition queryTool() {
        return new AiToolDefinition(
                "query_records",
                "Read records from an exposed, permission-checked entity. Use for listings and tabular "
                        + "reports by selecting specific fields. Read-only; results are capped.",
                "data",
                List.of(
                        new AiToolDefinition.Parameter(
                                "entity", "string",
                                "Entity name from the system catalogue (e.g. employees, budgets, invoices).", true),
                        new AiToolDefinition.Parameter(
                                "fields", "array<string>",
                                "Field names to return; omit for all non-sensitive fields.", false),
                        new AiToolDefinition.Parameter(
                                "filters", "array<object>",
                                "Filters: [{field,operator,value}]. Operators: EQUALS, NOT_EQUALS, CONTAINS, "
                                        + "STARTS_WITH, GREATER_THAN, GREATER_OR_EQUAL, LESS_THAN, LESS_OR_EQUAL, "
                                        + "IN, IS_NULL.", false),
                        new AiToolDefinition.Parameter(
                                "sort", "string",
                                "Sort field; prefix with '-' for descending (default: newest first).", false),
                        new AiToolDefinition.Parameter(
                                "limit", "integer",
                                "Maximum rows to return.", false)));
    }

    private AiToolDefinition aggregateTool() {
        return new AiToolDefinition(
                "aggregate_records",
                "Build a report: counts, sums, averages, minimum or maximum values, optionally grouped by a "
                        + "field. Read-only.",
                "data",
                List.of(
                        new AiToolDefinition.Parameter(
                                "entity", "string",
                                "Entity name from the system catalogue.", true),
                        new AiToolDefinition.Parameter(
                                "groupBy", "string",
                                "Optional field to group by.", false),
                        new AiToolDefinition.Parameter(
                                "metrics", "array<object>",
                                "Metrics: [{function,field}] where function is COUNT, SUM, AVG, MIN or MAX. "
                                        + "COUNT may omit the field.", false),
                        new AiToolDefinition.Parameter(
                                "filters", "array<object>",
                                "Optional filters, same shape as query_records.", false),
                        new AiToolDefinition.Parameter(
                                "limit", "integer",
                                "Maximum report rows to return.", false)));
    }

    // ------------------------------------------------------------------
    // Argument parsing (model output is untrusted)
    // ------------------------------------------------------------------

    private String required(Map<String, Object> args, String key) {
        String value = stringValue(args.get(key));
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException("Missing required tool argument: " + key);
        }
        return value;
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private Integer integerValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.valueOf(String.valueOf(value).trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private List<String> stringList(Map<String, Object> args, String key) {
        Object value = args.get(key);
        if (value == null) {
            return List.of();
        }
        if (value instanceof Collection<?> collection) {
            return collection.stream()
                    .filter(Objects::nonNull)
                    .map(String::valueOf)
                    .filter(text -> !text.isBlank())
                    .toList();
        }
        return Arrays.stream(String.valueOf(value).split(","))
                .map(String::trim)
                .filter(text -> !text.isEmpty())
                .toList();
    }

    private List<Map<String, Object>> mapList(Map<String, Object> args, String key) {
        Object value = args.get(key);
        if (!(value instanceof Collection<?> collection)) {
            return List.of();
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object item : collection) {
            if (item instanceof Map<?, ?> map) {
                Map<String, Object> normalised = new LinkedHashMap<>();
                map.forEach((mapKey, mapValue) -> normalised.put(String.valueOf(mapKey), mapValue));
                result.add(normalised);
            }
        }
        return result;
    }
}
