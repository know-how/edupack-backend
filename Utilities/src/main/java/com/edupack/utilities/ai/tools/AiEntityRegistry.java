package com.edupack.utilities.ai.tools;

import com.edupack.commons.exceptions.InvalidRequestException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EntityType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Resolves the curated, read-only entity allow-list against the live JPA
 * metamodel and enforces module read permissions.
 *
 * <p>Entities are never referenced by class at compile time — they are looked
 * up by simple class name from {@link AiToolProperties#getEntities()} — so this
 * component can live in the shared Utilities module without depending on any
 * domain module.
 *
 * <p>The module an entity belongs to is derived from its package using the same
 * rule as {@code ModulePermissionSyncService}: the first meaningful segment
 * after {@code com.edupack} (e.g. {@code com.edupack.Hr.context.Models} to
 * {@code Hr}, {@code com.edupack.financialcore.Model} to
 * {@code financialcore}). Authority keys are the upper-snake form of that name
 * ({@code HR}, {@code FINANCIALCORE}), matching the JWT authorities issued by
 * {@code JwtUserDetailsService}.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AiEntityRegistry {

    private static final Set<String> ADMIN_AUTHORITIES = Set.of("ROLE_ADMIN", "ADMIN");

    private static final Set<String> SKIP_SEGMENTS = Set.of(
            "api", "controller", "controllers", "rest", "service", "services",
            "model", "models", "context", "dto", "entity", "entities",
            "repository", "repositories", "dao", "impl", "utilities", "utility",
            "tools", "ai", "config", "configuration", "command", "commands"
    );

    private final AiToolProperties properties;

    @PersistenceContext
    private EntityManager entityManager;

    private volatile Snapshot snapshot;

    /** A resolved, permission-relevant view of one allow-listed entity. */
    public record ResolvedEntity(
            String logicalName,
            String entityName,
            String module,
            EntityType<?> type
    ) {}

    private record Snapshot(
            Map<String, ResolvedEntity> byKey,
            List<ResolvedEntity> all,
            Map<String, List<ResolvedEntity>> byModule
    ) {}

    // ------------------------------------------------------------------
    // Lookup
    // ------------------------------------------------------------------

    public Optional<ResolvedEntity> resolve(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(index().byKey().get(name.trim().toLowerCase(Locale.ROOT)));
    }

    public ResolvedEntity requireReadable(String name, Authentication authentication) {
        ResolvedEntity entity = resolve(name).orElseThrow(() ->
                new InvalidRequestException("Unknown or non-exposed entity: " + name));
        if (!canRead(entity.module(), authentication)) {
            throw new AiToolAccessDeniedException(
                    "You do not have read access to " + entity.module() + " records.");
        }
        return entity;
    }

    public Collection<ResolvedEntity> all() {
        return index().all();
    }

    public Map<String, List<ResolvedEntity>> byModule() {
        return index().byModule();
    }

    /** True when the caller is an admin or holds at least one GET/ANY route. */
    public boolean canReadAny(Authentication authentication) {
        if (isAdmin(authentication)) {
            return true;
        }
        return authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.contains(":GET:") || authority.contains(":ANY:"));
    }

    /** True when the caller is an admin or holds {@code MODULE:GET:…} / {@code MODULE:ANY:…}. */
    public boolean canRead(String module, Authentication authentication) {
        if (module == null || module.isBlank()) {
            return false;
        }
        if (isAdmin(authentication)) {
            return true;
        }
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        String key = authorityKey(module);
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.startsWith(key + ":GET:")
                        || authority.startsWith(key + ":ANY:"));
    }

    // ------------------------------------------------------------------
    // Field inspection
    // ------------------------------------------------------------------

    public List<String> simpleFieldNames(EntityType<?> type) {
        return type.getAttributes().stream()
                .filter(this::isReadableAttribute)
                .map(Attribute::getName)
                .sorted()
                .toList();
    }

    public Optional<Attribute<?, ?>> readableAttribute(EntityType<?> type, String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        String trimmed = name.trim();
        for (Attribute<?, ?> attribute : type.getAttributes()) {
            if (isReadableAttribute(attribute) && attribute.getName().equalsIgnoreCase(trimmed)) {
                return Optional.of(attribute);
            }
        }
        return Optional.empty();
    }

    public boolean isReadableAttribute(Attribute<?, ?> attribute) {
        return attribute.getPersistentAttributeType() == Attribute.PersistentAttributeType.BASIC
                && !isSensitive(attribute.getName());
    }

    public boolean hasAttribute(EntityType<?> type, String name) {
        return type.getAttributes().stream()
                .anyMatch(attribute -> attribute.getName().equalsIgnoreCase(name));
    }

    public boolean isSensitive(String fieldName) {
        if (fieldName == null) {
            return false;
        }
        String lower = fieldName.toLowerCase(Locale.ROOT);
        return properties.getSensitiveFieldTokens().stream()
                .anyMatch(token -> lower.contains(token.toLowerCase(Locale.ROOT)));
    }

    // ------------------------------------------------------------------
    // Module derivation
    // ------------------------------------------------------------------

    public static String moduleFor(Class<?> javaType) {
        String[] parts = javaType.getPackageName().split("\\.");
        for (int index = 0; index < parts.length - 1; index++) {
            if ("com".equals(parts[index]) && "edupack".equals(parts[index + 1])) {
                for (int moduleIndex = index + 2; moduleIndex < parts.length; moduleIndex++) {
                    String candidate = parts[moduleIndex];
                    if (!SKIP_SEGMENTS.contains(candidate.toLowerCase(Locale.ROOT))) {
                        return titleCase(candidate);
                    }
                }
                break;
            }
        }
        return "General";
    }

    public static String authorityKey(String module) {
        return module == null ? "" : module.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_");
    }

    private static String titleCase(String value) {
        String normalized = value.replaceAll("([a-z])([A-Z])", "$1 $2")
                .replace('_', ' ')
                .replace('-', ' ')
                .trim();
        return normalized.isEmpty()
                ? "General"
                : Character.toUpperCase(normalized.charAt(0)) + normalized.substring(1);
    }

    public static boolean isAdmin(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(ADMIN_AUTHORITIES::contains);
    }

    // ------------------------------------------------------------------
    // Snapshot construction (lazy, thread-safe)
    // ------------------------------------------------------------------

    private Snapshot index() {
        Snapshot current = snapshot;
        if (current != null) {
            return current;
        }
        synchronized (this) {
            if (snapshot != null) {
                return snapshot;
            }
            snapshot = buildSnapshot();
            return snapshot;
        }
    }

    private Snapshot buildSnapshot() {
        Map<String, EntityType<?>> bySimpleName = entityManager.getMetamodel().getEntities().stream()
                .collect(Collectors.toMap(
                        type -> type.getJavaType().getSimpleName().toLowerCase(Locale.ROOT),
                        type -> type,
                        (first, second) -> first
                ));

        Map<String, String> configured = properties.getEntities();
        List<ResolvedEntity> resolved = new ArrayList<>();
        Map<String, ResolvedEntity> byKey = new LinkedHashMap<>();
        Set<String> seenEntities = new java.util.HashSet<>();

        if (properties.isAllowAllEntities()) {
            bySimpleName.values().stream()
                    .sorted((left, right) -> left.getName().compareToIgnoreCase(right.getName()))
                    .forEach(type -> add(byKey, resolved, seenEntities,
                            type.getJavaType().getSimpleName(), type));
        }

        if (configured != null) {
            configured.forEach((logicalName, simpleName) -> {
                if (simpleName == null || simpleName.isBlank()) {
                    return;
                }
                EntityType<?> type = bySimpleName.get(simpleName.trim().toLowerCase(Locale.ROOT));
                if (type == null) {
                    log.warn("AI tools: configured entity '{}' (logical '{}') was not found in the JPA metamodel.",
                            simpleName, logicalName);
                    return;
                }
                add(byKey, resolved, seenEntities, logicalName, type);
            });
        }

        resolved.sort((left, right) -> left.logicalName().compareToIgnoreCase(right.logicalName()));
        Map<String, List<ResolvedEntity>> byModule = resolved.stream()
                .collect(Collectors.groupingBy(ResolvedEntity::module, java.util.TreeMap::new, Collectors.toList()));

        log.info("AI tools entity registry ready: {} entities across {} modules (allowAll={}).",
                resolved.size(), byModule.size(), properties.isAllowAllEntities());

        return new Snapshot(Map.copyOf(byKey), List.copyOf(resolved), Map.copyOf(byModule));
    }

    private void add(Map<String, ResolvedEntity> byKey,
                     List<ResolvedEntity> resolved,
                     Set<String> seenEntities,
                     String logicalName,
                     EntityType<?> type) {
        String entityName = type.getName();
        boolean firstTime = seenEntities.add(entityName);
        ResolvedEntity entity = new ResolvedEntity(
                logicalName,
                entityName,
                moduleFor(type.getJavaType()),
                type
        );
        String logicalKey = logicalName.toLowerCase(Locale.ROOT);
        byKey.putIfAbsent(logicalKey, entity);
        byKey.putIfAbsent(entityName.toLowerCase(Locale.ROOT), entity);
        if (firstTime) {
            resolved.add(entity);
        }
    }
}
