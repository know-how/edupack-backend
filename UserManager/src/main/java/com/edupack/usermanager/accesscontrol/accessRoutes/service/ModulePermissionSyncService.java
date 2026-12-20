package com.edupack.usermanager.accesscontrol.accessRoutes.service;

import com.edupack.usermanager.accesscontrol.accessRoutes.dao.ModuleRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.dao.RouteRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.SystemModule;
import com.edupack.usermanager.user.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * The single source of truth for API permissions.
 *
 * <p>Every handler exposed by Spring MVC becomes one {@link Route}
 * (module + HTTP method + path). Syncing materialises the live API surface as
 * one {@link SystemModule} per module and one route per API function.
 *
 * <p>Groups own routes directly ({@code UserGroup.route}); a user inherits all
 * routes of all their groups and only ever sees those. The same lookup rejects
 * calls to unassigned endpoints. The {@code ADMIN} group bypasses the check.
 */
@Service
@Slf4j
public class ModulePermissionSyncService {

    private static final long DISCOVERY_CACHE_TTL_MS = 5 * 60 * 1000L;
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();
    private static final Set<String> ADMIN_AUTHORITIES = Set.of("ROLE_ADMIN", "ADMIN");
    private static final String ADMIN_GROUP = "ADMIN";
    private static final Set<String> PUBLIC_CATALOGUE_PATHS = Set.of(
            "/v1/access-control/functions",
            "/v1/user/my-profile",
            "/v1/user/update-my-account/my-account",
            "/v1/system-modules/visibility",
            "/v1/events/calendar",
            "/v1/settings/countries/default",
            "/v1/settings/countries/all",
            "/v1/parameters/holiday-types/all"
    );
    private static final List<String> PROTECTED_PREFIXES = List.of("/v1/", "/api/");

    private final RequestMappingHandlerMapping handlerMapping;
    private final ModuleRepository moduleRepository;
    private final RouteRepository routeRepository;

    public ModulePermissionSyncService(
            @Lazy @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping handlerMapping,
            ModuleRepository moduleRepository,
            RouteRepository routeRepository) {
        this.handlerMapping = handlerMapping;
        this.moduleRepository = moduleRepository;
        this.routeRepository = routeRepository;
    }

    private volatile Catalogue catalogue;
    private volatile long catalogueCachedAt;

    public record DiscoveredFunction(String module, String method, String path, String handler) {
    }

    public record SyncResult(int modules, int routes, int skipped) {
    }

    public record RouteView(long id, String name, String method, String path, String functionName,
                            String status, boolean enabled) {
    }

    public record ModuleRoutes(String module, List<RouteView> routes) {
    }

    public record RouteFunction(String module, String method, String path, String name, String functionName,
                                String status, boolean enabled) {
    }

    private record IndexedFunction(DiscoveredFunction function, String pattern, boolean anyMethod) {
    }

    private record Catalogue(List<DiscoveredFunction> functions,
                             Map<String, List<IndexedFunction>> functionsByMethod) {
    }

    /** Full catalogue, used by the sync. */
    public List<DiscoveredFunction> discover() {
        return catalogue().functions();
    }

    /** Only the routes granted to the current user (everything for an admin). */
    @Transactional(readOnly = true)
    public List<RouteFunction> routes(Authentication authentication) {
        Set<String> granted = isAdmin(authentication) ? null : grantedAuthorities(authentication);
        Map<String, String> functionNames = functionNamesByRoute();
        return routeRepository.findAll().stream()
                .filter(route -> !isInfrastructurePath(route.getPath()))
                .filter(route -> granted == null || granted.contains(authorityName(route)))
                .sorted(Comparator
                        .comparing(ModulePermissionSyncService::moduleNameOf)
                        .thenComparing(Route::getPath)
                        .thenComparing(Route::getMethod))
                .map(route -> new RouteFunction(moduleNameOf(route), route.getMethod(),
                        route.getPath(), route.getName(),
                        functionNames.getOrDefault(routeKey(route), route.getName()),
                        route.getStatus(), route.isEnabled()))
                .toList();
    }

    /** Routes grouped by module for group creation; filtered for non-admins. */
    @Transactional(readOnly = true)
    public List<ModuleRoutes> routeCatalogue(Authentication authentication) {
        Set<String> granted = isAdmin(authentication) ? null : grantedAuthorities(authentication);
        Map<String, String> functionNames = functionNamesByRoute();
        Map<String, List<RouteView>> byModule = new TreeMap<>();
        routeRepository.findAll().stream()
                .filter(route -> !isInfrastructurePath(route.getPath()))
                .filter(route -> granted == null || granted.contains(authorityName(route)))
                .sorted(Comparator.comparing(Route::getPath).thenComparing(Route::getMethod))
                .forEach(route -> {
                    String module = moduleNameOf(route);
                    byModule.computeIfAbsent(module, key -> new ArrayList<>())
                            .add(new RouteView(route.getId(), route.getName(),
                                    route.getMethod(), route.getPath(),
                                    functionNames.getOrDefault(routeKey(route), route.getName()),
                                    route.getStatus(), route.isEnabled()));
                });
        return byModule.entrySet().stream()
                .map(entry -> new ModuleRoutes(entry.getKey(), entry.getValue()))
                .toList();
    }

    /**
     * The authority a request must hold. Empty means the path is not part of
     * the permission catalogue (static resources, error dispatch, or the
     * filtered self-service catalogue endpoints).
     */
    public Optional<String> requiredAuthority(String method, String path) {
        if (PUBLIC_CATALOGUE_PATHS.contains(path)) {
            return Optional.empty();
        }

        Catalogue current = catalogue();
        String lookupMethod = "HEAD".equals(method) ? "GET" : method;
        List<IndexedFunction> candidates = new ArrayList<>(
                current.functionsByMethod().getOrDefault(lookupMethod, List.of()));
        if (!"ANY".equals(lookupMethod)) {
            candidates.addAll(current.functionsByMethod().getOrDefault("ANY", List.of()));
        }

        Comparator<IndexedFunction> mostSpecificFirst = Comparator
                .comparing(IndexedFunction::anyMethod)
                .thenComparing(IndexedFunction::pattern, PATH_MATCHER.getPatternComparator(path));

        return candidates.stream()
                .filter(candidate -> PATH_MATCHER.match(candidate.pattern(), path))
                .min(mostSpecificFirst)
                .map(candidate -> authorityName(candidate.function()));
    }

    /** API paths always require an assigned route; there is no implicit access. */
    public static boolean isProtectedApiPath(String path) {
        return PROTECTED_PREFIXES.stream().anyMatch(path::startsWith);
    }

    /** Endpoints every authenticated user may call because they return their own data. */
    public static boolean isPublicCataloguePath(String path) {
        return PUBLIC_CATALOGUE_PATHS.contains(path);
    }

    public static boolean isAdmin(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return false;
        }
        if (authentication.getPrincipal() instanceof User user
                && user.getUserGroups().stream()
                        .anyMatch(group -> ADMIN_GROUP.equalsIgnoreCase(group.getName()))) {
            return true;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(ADMIN_AUTHORITIES::contains);
    }

    @Transactional
    public SyncResult sync() {
        List<DiscoveredFunction> functions = refreshCatalogue(true).functions();

        Map<String, SystemModule> modulesByName = moduleRepository.findAll().stream()
                .collect(Collectors.toMap(SystemModule::getName, module -> module,
                        (first, second) -> first, HashMap::new));
        Map<String, Route> routesByFunction = routeRepository.findAll().stream()
                .collect(Collectors.toMap(ModulePermissionSyncService::routeKey, route -> route,
                        (first, second) -> first, HashMap::new));

        int newModules = 0;
        int newRoutes = 0;
        int skipped = 0;

        for (DiscoveredFunction function : functions) {
            SystemModule module = modulesByName.get(function.module());
            if (module == null) {
                module = new SystemModule();
                module.setName(function.module());
                module = moduleRepository.save(module);
                modulesByName.put(function.module(), module);
                newModules++;
            }

            String routeKey = routeKey(function);
            if (routesByFunction.containsKey(routeKey)) {
                skipped++;
                continue;
            }

            Route route = new Route();
            route.setName(routeName(function));
            route.setMethod(function.method());
            route.setPath(function.path());
            route.setSystemModule(module);
            route = routeRepository.save(route);
            routesByFunction.put(routeKey, route);
            newRoutes++;
        }

        log.info("Module permission sync: {} new modules, {} new routes, {} already present",
                newModules, newRoutes, skipped);
        return new SyncResult(newModules, newRoutes, skipped);
    }

    public static String authorityName(DiscoveredFunction function) {
        return authorityName(function.module(), function.method(), function.path());
    }

    public static String authorityName(Route route) {
        return authorityName(moduleNameOf(route), route.getMethod(), route.getPath());
    }

    private static String moduleNameOf(Route route) {
        return route.getSystemModule() == null
                || route.getSystemModule().getName() == null
                ? "System"
                : route.getSystemModule().getName();
    }

    private static String authorityName(String module, String method, String path) {
        String moduleKey = module.toUpperCase().replaceAll("[^A-Z0-9]+", "_");
        return moduleKey + ":" + method + ":" + path;
    }

    private Map<String, String> functionNamesByRoute() {
        return discover().stream().collect(Collectors.toMap(
                ModulePermissionSyncService::routeKey,
                DiscoveredFunction::handler,
                (first, second) -> first,
                HashMap::new));
    }

    private static String routeKey(DiscoveredFunction function) {
        return function.method() + ":" + function.path();
    }

    private static String routeKey(Route route) {
        return route.getMethod() + ":" + route.getPath();
    }

    private static String routeName(DiscoveredFunction function) {
        return function.method() + " " + function.path();
    }

    private Catalogue catalogue() {
        Catalogue cached = catalogue;
        if (cached != null && System.currentTimeMillis() - catalogueCachedAt < DISCOVERY_CACHE_TTL_MS) {
            return cached;
        }
        return refreshCatalogue(false);
    }

    private synchronized Catalogue refreshCatalogue(boolean force) {
        if (!force && catalogue != null
                && System.currentTimeMillis() - catalogueCachedAt < DISCOVERY_CACHE_TTL_MS) {
            return catalogue;
        }

        List<DiscoveredFunction> functions = scanHandlers();
        Map<String, List<IndexedFunction>> functionsByMethod = new HashMap<>();
        for (DiscoveredFunction function : functions) {
            IndexedFunction indexed = new IndexedFunction(
                    function, function.path(), "ANY".equals(function.method()));
            functionsByMethod.computeIfAbsent(function.method(), key -> new ArrayList<>()).add(indexed);
        }

        catalogue = new Catalogue(functions, Map.copyOf(functionsByMethod));
        catalogueCachedAt = System.currentTimeMillis();
        return catalogue;
    }

    private List<DiscoveredFunction> scanHandlers() {
        if (handlerMapping == null) {
            return List.of();
        }
        return handlerMapping.getHandlerMethods().entrySet().stream()
                .flatMap(entry -> {
                    RequestMappingInfo mapping = entry.getKey();
                    HandlerMethod handler = entry.getValue();
                    Set<String> paths;
                    if (mapping.getPathPatternsCondition() != null) {
                        paths = mapping.getPathPatternsCondition().getPatterns().stream()
                                .map(pattern -> pattern.getPatternString())
                                .collect(Collectors.toSet());
                    } else if (mapping.getPatternsCondition() != null) {
                        paths = mapping.getPatternsCondition().getPatterns();
                    } else {
                        paths = Set.of();
                    }
                    Set<String> methods = mapping.getMethodsCondition().getMethods().isEmpty()
                            ? Set.of("ANY")
                            : mapping.getMethodsCondition().getMethods().stream()
                                    .map(Enum::name)
                                    .collect(Collectors.toSet());

                    return paths.stream().flatMap(path -> methods.stream().map(method ->
                            new DiscoveredFunction(
                                    moduleName(handler.getBeanType(), path),
                                    method,
                                    path,
                                    handler.getMethod().getName()
                            )));
                })
                .filter(function -> !isInfrastructurePath(function.path()))
                .distinct()
                .sorted(Comparator.comparing(DiscoveredFunction::module)
                        .thenComparing(DiscoveredFunction::path)
                        .thenComparing(DiscoveredFunction::method))
                .toList();
    }

    private static Set<String> grantedAuthorities(Authentication authentication) {
        if (authentication == null) {
            return Set.of();
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }

    static String moduleName(Class<?> handlerType, String path) {
        String[] packageParts = handlerType.getPackageName().split("\\.");
        for (int index = 0; index < packageParts.length - 1; index++) {
            if ("com".equals(packageParts[index]) && "edupack".equals(packageParts[index + 1])) {
                for (int moduleIndex = index + 2; moduleIndex < packageParts.length; moduleIndex++) {
                    String candidate = packageParts[moduleIndex];
                    if (!Set.of("api", "controller", "controllers", "rest", "service").contains(candidate.toLowerCase())) {
                        return titleCase(candidate);
                    }
                }
                break;
            }
        }

        String[] pathParts = path.split("/");
        for (String part : pathParts) {
            if (!part.isBlank() && !part.matches("v\\d+") && !"api".equalsIgnoreCase(part)) {
                return titleCase(part.replaceAll("[{}_-]", " "));
            }
        }
        return "General";
    }

    static String titleCase(String value) {
        String normalized = value.replaceAll("([a-z])([A-Z])", "$1 $2")
                .replace('_', ' ')
                .replace('-', ' ')
                .trim();
        return normalized.isEmpty()
                ? "General"
                : Character.toUpperCase(normalized.charAt(0)) + normalized.substring(1);
    }

    static boolean isInfrastructurePath(String path) {
        return path.startsWith("/actuator")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/webjars")
                || "/error".equals(path);
    }
}
