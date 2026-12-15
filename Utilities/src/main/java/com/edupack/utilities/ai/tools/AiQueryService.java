package com.edupack.utilities.ai.tools;

import com.edupack.commons.exceptions.InvalidRequestException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EntityType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Generic, read-only query and aggregation engine over allow-listed JPA
 * entities.
 *
 * <p>Safety properties:
 * <ul>
 *   <li>The entity must be in {@link AiToolProperties#getEntities()} and the
 *       caller must hold read authority for its module.</li>
 *   <li>Only BASIC (scalar/enum/temporal) attributes may be selected,
 *       filtered, grouped or aggregated.</li>
 *   <li>Sensitive fields are rejected.</li>
 *   <li>Soft-deleted rows are excluded unless explicitly filtered.</li>
 *   <li>Rows are always capped by {@link AiToolProperties#getMaxRows()}.</li>
 *   <li>Queries are built with the Criteria API — model input is never
 *       concatenated into a query string.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class AiQueryService {

    private static final Set<String> OPERATORS = Set.of(
            "EQUALS", "NOT_EQUALS", "CONTAINS", "STARTS_WITH",
            "GREATER_THAN", "GREATER_OR_EQUAL", "LESS_THAN", "LESS_OR_EQUAL",
            "IN", "IS_NULL"
    );

    private final AiEntityRegistry registry;
    private final AiToolProperties properties;

    @PersistenceContext
    private EntityManager entityManager;

    // ------------------------------------------------------------------
    // Read records / build tabular reports
    // ------------------------------------------------------------------

    public List<Map<String, Object>> query(String entityName,
                                           List<String> requestedFields,
                                           List<Map<String, Object>> filters,
                                           String sort,
                                           Integer requestedLimit,
                                           Authentication authentication) {
        AiEntityRegistry.ResolvedEntity entity = registry.requireReadable(entityName, authentication);
        EntityType<?> type = entity.type();

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
        Root<?> root = cq.from(type.getJavaType());

        List<String> fields = resolveFields(type, requestedFields);
        List<Selection<?>> selections = new ArrayList<>(fields.size());
        for (String field : fields) {
            selections.add(root.get(field));
        }
        cq.multiselect(selections);

        List<Predicate> predicates = buildPredicates(cb, root, type, filters);
        if (!predicates.isEmpty()) {
            cq.where(predicates.toArray(Predicate[]::new));
        }
        applySort(cb, cq, root, type, sort);

        TypedQuery<Object[]> query = entityManager.createQuery(cq)
                .setMaxResults(normalizeLimit(requestedLimit));

        return query.getResultList().stream()
                .map(row -> toRowMap(fields, row))
                .toList();
    }

    // ------------------------------------------------------------------
    // Reports: counts / sums / averages / min / max, optionally grouped
    // ------------------------------------------------------------------

    public List<Map<String, Object>> aggregate(String entityName,
                                               String groupBy,
                                               List<Map<String, Object>> metrics,
                                               List<Map<String, Object>> filters,
                                               Integer requestedLimit,
                                               Authentication authentication) {
        AiEntityRegistry.ResolvedEntity entity = registry.requireReadable(entityName, authentication);
        EntityType<?> type = entity.type();

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
        Root<?> root = cq.from(type.getJavaType());

        List<Selection<?>> selections = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        Path<?> groupPath = null;
        if (groupBy != null && !groupBy.isBlank()) {
            Attribute<?, ?> groupAttribute = registry.readableAttribute(type, groupBy)
                    .orElseThrow(() -> new InvalidRequestException("Field not groupable: " + groupBy));
            groupPath = root.get(groupAttribute.getName());
            selections.add(groupPath);
            labels.add(groupAttribute.getName());
        }

        List<Map<String, Object>> requestedMetrics = (metrics == null || metrics.isEmpty())
                ? List.of(Map.of("function", "COUNT"))
                : metrics;

        for (Map<String, Object> metric : requestedMetrics) {
            if (metric == null) {
                continue;
            }
            String function = stringValue(metric.get("function"));
            function = function == null ? "COUNT" : function.trim().toUpperCase(Locale.ROOT);
            String field = stringValue(metric.get("field"));

            switch (function) {
                case "COUNT" -> {
                    if (field == null || field.isBlank()) {
                        selections.add(cb.count(root));
                        labels.add("count");
                    } else {
                        Attribute<?, ?> attribute = registry.readableAttribute(type, field)
                                .orElseThrow(() -> new InvalidRequestException("Field not countable: " + field));
                        selections.add(cb.count(root.get(attribute.getName())));
                        labels.add("count_" + attribute.getName());
                    }
                }
                case "SUM", "AVG", "MIN", "MAX" -> {
                    if (field == null || field.isBlank()) {
                        throw new InvalidRequestException(function + " requires a numeric field.");
                    }
                    Attribute<?, ?> attribute = registry.readableAttribute(type, field)
                            .orElseThrow(() -> new InvalidRequestException("Field not aggregatable: " + field));
                    Expression<BigDecimal> numeric = root.get(attribute.getName()).as(BigDecimal.class);
                    switch (function) {
                        case "SUM" -> selections.add(cb.sum(numeric));
                        case "AVG" -> selections.add(cb.avg(numeric));
                        case "MIN" -> selections.add(cb.least(numeric));
                        default -> selections.add(cb.greatest(numeric));
                    }
                    labels.add(function.toLowerCase(Locale.ROOT) + "_" + attribute.getName());
                }
                default -> throw new InvalidRequestException("Unsupported aggregate function: " + function);
            }
        }

        cq.multiselect(selections);
        List<Predicate> predicates = buildPredicates(cb, root, type, filters);
        if (!predicates.isEmpty()) {
            cq.where(predicates.toArray(Predicate[]::new));
        }
        if (groupPath != null) {
            cq.groupBy(groupPath);
            cq.orderBy(cb.asc(groupPath));
        }

        TypedQuery<Object[]> query = entityManager.createQuery(cq)
                .setMaxResults(normalizeLimit(requestedLimit));

        return query.getResultList().stream()
                .map(row -> toRowMap(labels, row))
                .toList();
    }

    // ------------------------------------------------------------------
    // Field selection
    // ------------------------------------------------------------------

    private List<String> resolveFields(EntityType<?> type, List<String> requestedFields) {
        if (requestedFields == null || requestedFields.isEmpty()) {
            return registry.simpleFieldNames(type);
        }
        LinkedHashSet<String> fields = new LinkedHashSet<>();
        for (String requested : requestedFields) {
            if (requested == null || requested.isBlank()) {
                continue;
            }
            Attribute<?, ?> attribute = registry.readableAttribute(type, requested)
                    .orElseThrow(() -> new InvalidRequestException("Field not queryable: " + requested));
            fields.add(attribute.getName());
        }
        return fields.isEmpty() ? registry.simpleFieldNames(type) : List.copyOf(fields);
    }

    // ------------------------------------------------------------------
    // Predicates
    // ------------------------------------------------------------------

    private List<Predicate> buildPredicates(CriteriaBuilder cb,
                                            Root<?> root,
                                            EntityType<?> type,
                                            List<Map<String, Object>> filters) {
        List<Predicate> predicates = new ArrayList<>();
        boolean deletedFiltered = false;

        if (filters != null) {
            for (Map<String, Object> filter : filters) {
                if (filter == null) {
                    continue;
                }
                String field = stringValue(filter.get("field"));
                if (field == null || field.isBlank()) {
                    continue;
                }
                String operator = stringValue(filter.get("operator"));
                operator = operator == null ? "EQUALS" : operator.trim().toUpperCase(Locale.ROOT);
                if (!OPERATORS.contains(operator)) {
                    throw new InvalidRequestException("Unsupported filter operator: " + operator);
                }
                Attribute<?, ?> attribute = registry.readableAttribute(type, field)
                        .orElseThrow(() -> new InvalidRequestException("Field not filterable: " + field));
                if ("deleted".equalsIgnoreCase(attribute.getName())) {
                    deletedFiltered = true;
                }
                Path<Object> path = root.get(attribute.getName());
                predicates.add(toPredicate(cb, path, attribute.getJavaType(), operator, filter.get("value")));
            }
        }

        if (!deletedFiltered && registry.hasAttribute(type, "deleted")) {
            predicates.add(cb.equal(root.get("deleted"), false));
        }
        return predicates;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Predicate toPredicate(CriteriaBuilder cb,
                                  Path<Object> path,
                                  Class<?> javaType,
                                  String operator,
                                  Object value) {
        switch (operator) {
            case "IS_NULL":
                return cb.isNull(path);
            case "IN": {
                List<Object> values = new ArrayList<>();
                if (value instanceof Collection<?> collection) {
                    for (Object item : collection) {
                        values.add(coerce(javaType, item));
                    }
                } else if (value != null) {
                    values.add(coerce(javaType, value));
                }
                if (values.isEmpty()) {
                    return cb.disjunction();
                }
                return path.in(values);
            }
            case "CONTAINS": {
                requireTextual(javaType, operator);
                String text = String.valueOf(value).toLowerCase(Locale.ROOT);
                return cb.like(cb.lower(path.as(String.class)), "%" + text + "%");
            }
            case "STARTS_WITH": {
                requireTextual(javaType, operator);
                String text = String.valueOf(value).toLowerCase(Locale.ROOT);
                return cb.like(cb.lower(path.as(String.class)), text + "%");
            }
            case "NOT_EQUALS":
                return cb.notEqual(path, coerce(javaType, value));
            case "GREATER_THAN":
                return cb.greaterThan(path.as(Comparable.class), (Comparable) coerce(javaType, value));
            case "GREATER_OR_EQUAL":
                return cb.greaterThanOrEqualTo(path.as(Comparable.class), (Comparable) coerce(javaType, value));
            case "LESS_THAN":
                return cb.lessThan(path.as(Comparable.class), (Comparable) coerce(javaType, value));
            case "LESS_OR_EQUAL":
                return cb.lessThanOrEqualTo(path.as(Comparable.class), (Comparable) coerce(javaType, value));
            default:
                return cb.equal(path, coerce(javaType, value));
        }
    }

    private void requireTextual(Class<?> javaType, String operator) {
        if (javaType != String.class) {
            throw new InvalidRequestException(operator + " is only supported on text fields.");
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object coerce(Class<?> target, Object raw) {
        if (raw == null) {
            return null;
        }
        if (target.isInstance(raw)) {
            return raw;
        }
        String text = String.valueOf(raw).trim();
        if (target == String.class) {
            return text;
        }
        if (target == Long.class || target == long.class) {
            return Long.valueOf(text);
        }
        if (target == Integer.class || target == int.class) {
            return Integer.valueOf(text);
        }
        if (target == Short.class || target == short.class) {
            return Short.valueOf(text);
        }
        if (target == Double.class || target == double.class) {
            return Double.valueOf(text);
        }
        if (target == Float.class || target == float.class) {
            return Float.valueOf(text);
        }
        if (target == Boolean.class || target == boolean.class) {
            return Boolean.valueOf(text);
        }
        if (target == BigDecimal.class) {
            return new BigDecimal(text);
        }
        if (target == BigInteger.class) {
            return new BigInteger(text);
        }
        if (target.isEnum()) {
            return Enum.valueOf((Class<? extends Enum>) target, text);
        }
        if (target == LocalDate.class) {
            return LocalDate.parse(text);
        }
        if (target == LocalDateTime.class) {
            return LocalDateTime.parse(text);
        }
        throw new InvalidRequestException("Cannot filter on type " + target.getSimpleName() + ".");
    }

    // ------------------------------------------------------------------
    // Sorting / limits / output
    // ------------------------------------------------------------------

    private void applySort(CriteriaBuilder cb,
                           CriteriaQuery<?> cq,
                           Root<?> root,
                           EntityType<?> type,
                           String sort) {
        String field = sort;
        boolean descending = false;

        if (field == null || field.isBlank()) {
            field = registry.hasAttribute(type, "createdDate") ? "createdDate" : "id";
            descending = "createdDate".equals(field);
        } else if (field.startsWith("-")) {
            descending = true;
            field = field.substring(1);
        }

        final String sortField = field;
        Attribute<?, ?> attribute = type.getAttributes().stream()
                .filter(candidate -> candidate.getName().equalsIgnoreCase(sortField))
                .filter(candidate -> candidate.getPersistentAttributeType() == Attribute.PersistentAttributeType.BASIC)
                .findFirst()
                .orElse(null);
        if (attribute == null) {
            return;
        }
        cq.orderBy(descending ? cb.desc(root.get(attribute.getName())) : cb.asc(root.get(attribute.getName())));
    }

    private int normalizeLimit(Integer requested) {
        int max = Math.max(1, properties.getMaxRows());
        if (requested == null || requested <= 0) {
            return Math.min(Math.max(1, properties.getDefaultRows()), max);
        }
        return Math.min(requested, max);
    }

    private Map<String, Object> toRowMap(List<String> labels, Object[] row) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int index = 0; index < labels.size(); index++) {
            map.put(labels.get(index), normalize(row[index]));
        }
        return map;
    }

    private Object normalize(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Enum<?> enumeration) {
            return enumeration.name();
        }
        if (value instanceof java.util.Date date) {
            return date.toInstant().toString();
        }
        if (value instanceof TemporalAccessor) {
            return value.toString();
        }
        if (value instanceof byte[]) {
            return null;
        }
        if (value instanceof Character character) {
            return character.toString();
        }
        return value;
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
