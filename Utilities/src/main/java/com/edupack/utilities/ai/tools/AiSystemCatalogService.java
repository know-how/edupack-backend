package com.edupack.utilities.ai.tools;

import jakarta.persistence.metamodel.Attribute;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Read-only "know the system" catalogue: modules, exposed entities and their
 * fields. This is metadata only — no row data is returned here. Access to a
 * module's metadata follows the same read permission as its data.
 */
@Service
@RequiredArgsConstructor
public class AiSystemCatalogService {

    private final AiEntityRegistry registry;

    public record ModuleSummary(String module, int entities, boolean readable) {}

    public record EntitySummary(String name, String entity, String module, int fields, boolean readable) {}

    public record EntityField(
            String name,
            String type,
            boolean association,
            boolean sensitive,
            boolean queryable
    ) {}

    public record EntityDetails(
            String name,
            String entity,
            String module,
            boolean readable,
            List<EntityField> fields
    ) {}

    public record SystemOverview(
            List<ModuleSummary> modules,
            List<EntitySummary> entities
    ) {}

    public SystemOverview overview(Authentication authentication) {
        return new SystemOverview(modules(authentication), entities(authentication));
    }

    public List<ModuleSummary> modules(Authentication authentication) {
        return registry.byModule().entrySet().stream()
                .map(entry -> new ModuleSummary(
                        entry.getKey(),
                        entry.getValue().size(),
                        registry.canRead(entry.getKey(), authentication)))
                .sorted(Comparator.comparing(ModuleSummary::module, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<EntitySummary> entities(Authentication authentication) {
        return registry.all().stream()
                .map(entity -> new EntitySummary(
                        entity.logicalName(),
                        entity.entityName(),
                        entity.module(),
                        registry.simpleFieldNames(entity.type()).size(),
                        registry.canRead(entity.module(), authentication)))
                .sorted(Comparator
                        .comparing(EntitySummary::module, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(EntitySummary::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public EntityDetails describe(String entityName, Authentication authentication) {
        AiEntityRegistry.ResolvedEntity entity = registry.requireReadable(entityName, authentication);
        List<EntityField> fields = entity.type().getAttributes().stream()
                .map(attribute -> new EntityField(
                        attribute.getName(),
                        attribute.getJavaType().getSimpleName(),
                        attribute.getPersistentAttributeType() != Attribute.PersistentAttributeType.BASIC,
                        registry.isSensitive(attribute.getName()),
                        registry.isReadableAttribute(attribute)))
                .sorted(Comparator.comparing(EntityField::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
        return new EntityDetails(
                entity.logicalName(),
                entity.entityName(),
                entity.module(),
                true,
                fields);
    }
}
