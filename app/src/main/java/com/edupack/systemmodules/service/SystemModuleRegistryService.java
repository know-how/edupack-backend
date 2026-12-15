package com.edupack.systemmodules.service;

import com.edupack.systemmodules.model.SystemModuleRegistry;
import com.edupack.systemmodules.repository.SystemModuleRegistryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class SystemModuleRegistryService {

    private static final Set<String> STATUSES = Set.of("ACTIVE", "MAINTENANCE", "DISABLED");

    private final SystemModuleRegistryRepository repository;

    public SystemModuleRegistryService(SystemModuleRegistryRepository repository) {
        this.repository = repository;
    }

    public record ModuleView(Long id, String route, String displayName, String category,
                             String status, boolean visible) {
    }

    public record ModuleRegistration(String route, String displayName, String category) {
    }

    public record ModuleUpdate(String displayName, String category, String status, Boolean visible) {
    }

    @Transactional(readOnly = true)
    public List<ModuleView> list() {
        return repository.findByDeletedFalseOrderByCategoryAscDisplayNameAsc().stream()
                .map(this::view)
                .toList();
    }

    @Transactional
    public List<ModuleView> register(List<ModuleRegistration> registrations) {
        if (registrations == null) {
            return list();
        }
        for (ModuleRegistration registration : registrations) {
            String route = normalizeRoute(registration.route());
            if (route == null) {
                continue;
            }
            SystemModuleRegistry module = repository.findByRouteAndDeletedFalse(route)
                    .orElseGet(() -> {
                        SystemModuleRegistry created = new SystemModuleRegistry();
                        created.setRoute(route);
                        return created;
                    });
            if (!StringUtils.hasText(module.getDisplayName())) {
                module.setDisplayName(trimToNull(registration.displayName()));
            }
            if (!StringUtils.hasText(module.getCategory())) {
                module.setCategory(trimToNull(registration.category()));
            }
            module.setActive(true);
            module.setDeleted(false);
            repository.save(module);
        }
        repository.flush();
        return list();
    }

    @Transactional
    public ModuleView update(Long id, ModuleUpdate update) {
        SystemModuleRegistry module = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Module setting not found"));
        if (update == null) {
            return view(module);
        }
        if (update.displayName() != null) {
            module.setDisplayName(trimToNull(update.displayName()));
        }
        if (update.category() != null) {
            module.setCategory(trimToNull(update.category()));
        }
        if (update.status() != null) {
            String status = update.status().trim().toUpperCase(Locale.ROOT);
            if (!STATUSES.contains(status)) {
                throw new IllegalArgumentException("Unsupported module status: " + update.status());
            }
            module.setStatus(status);
        }
        if (update.visible() != null) {
            module.setVisible(update.visible());
        }
        if ("DISABLED".equals(module.getStatus())) {
            module.setVisible(false);
        }
        if ("/system-settings".equals(module.getRoute())
                && (!module.isVisible() || "DISABLED".equals(module.getStatus()))) {
            throw new IllegalArgumentException("System Settings must remain visible and active");
        }
        return view(repository.save(module));
    }

    private ModuleView view(SystemModuleRegistry module) {
        return new ModuleView(module.getId(), module.getRoute(), module.getDisplayName(),
                module.getCategory(), module.getStatus(), module.isVisible());
    }

    private String normalizeRoute(String route) {
        if (!StringUtils.hasText(route)) {
            return null;
        }
        String normalized = route.trim();
        return normalized.startsWith("/") ? normalized : "/" + normalized;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
