package com.edupack.systemmodules.api;

import com.edupack.systemmodules.service.SystemModuleRegistryService;
import com.edupack.systemmodules.service.SystemModuleRegistryService.ModuleRegistration;
import com.edupack.systemmodules.service.SystemModuleRegistryService.ModuleUpdate;
import com.edupack.systemmodules.service.SystemModuleRegistryService.ModuleView;
import com.edupack.usermanager.accesscontrol.accessRoutes.dao.RouteRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@RestController
@Tag(name = "System Modules")
@RequestMapping("/v1/system-modules")
public class SystemModuleRegistryController {

    private static final Set<String> FUNCTION_STATUSES = Set.of("ACTIVE", "MAINTENANCE", "DISABLED");

    private final SystemModuleRegistryService service;
    private final RouteRepository routeRepository;

    public SystemModuleRegistryController(SystemModuleRegistryService service,
                                          RouteRepository routeRepository) {
        this.service = service;
        this.routeRepository = routeRepository;
    }

    public record FunctionUpdate(String status, Boolean enabled) {
    }

    public record FunctionView(Long id, String name, String method, String path,
                               String status, boolean enabled) {
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "List configured system modules")
    public List<ModuleView> list() {
        return service.list();
    }

    @GetMapping("/visibility")
    @Operation(summary = "List module availability for the desktop shell")
    public List<ModuleView> visibility() {
        return service.list();
    }

    @PostMapping("/register")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Register newly available desktop modules")
    public List<ModuleView> register(@RequestBody List<ModuleRegistration> registrations) {
        return service.register(registrations);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Update a system module's display or availability settings")
    public ModuleView update(@PathVariable Long id, @RequestBody ModuleUpdate update) {
        try {
            return service.update(id, update);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        }
    }

    @PutMapping("/functions/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Update an API function's availability")
    public FunctionView updateFunction(@PathVariable Long id, @RequestBody FunctionUpdate update) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "API function not found"));
        if (update != null && update.status() != null) {
            String status = update.status().trim().toUpperCase(Locale.ROOT);
            if (!FUNCTION_STATUSES.contains(status)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Unsupported function status: " + update.status());
            }
            route.setStatus(status);
            route.setEnabled(!"DISABLED".equals(status));
        }
        if (update != null && update.enabled() != null) {
            route.setEnabled(update.enabled());
            if (!update.enabled()) {
                route.setStatus("DISABLED");
            } else if ("DISABLED".equals(route.getStatus())) {
                route.setStatus("ACTIVE");
            }
        }
        route = routeRepository.save(route);
        return new FunctionView(route.getId(), route.getName(), route.getMethod(), route.getPath(),
                route.getStatus(), route.isEnabled());
    }
}
