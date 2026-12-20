package com.edupack.seed;

import com.edupack.assetmanagement.Model.AssetLocation;
import com.edupack.assetmanagement.services.AssetConfigurationService;
import com.edupack.assetmanagement.services.commands.AssetLocationCommand;
import com.edupack.financialcore.Repositories.CostCenterRepository;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.Repositories.CampusRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.dao.RouteRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.ModulePermissionSyncService;
import com.edupack.usermanager.group.Models.UserGroup;
import com.edupack.usermanager.group.Repositories.GroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class OrgPermissionSeeder {

    private final SeedContext context;
    private final CampusRepository campusRepository;
    private final AssetConfigurationService assetConfigurationService;
    private final CostCenterRepository costCenterRepository;
    private final ModulePermissionSyncService permissionSyncService;
    private final RouteRepository routeRepository;
    private final GroupRepository groupRepository;

    public void seed() {
        context.setMainCampus(ensureCampus("MAIN", "Main Campus", "Harare"));
        context.setCityCampus(ensureCampus("CITY", "City Campus", "Harare CBD"));
        context.setMainLocation(ensureLocation(context.getMainCampus(), "MAIN-BLK-A", "Main Campus - Administration Block"));
        context.setCityLocation(ensureLocation(context.getCityCampus(), "CITY-TWR", "City Campus - Main Tower"));

        permissionSyncService.sync();

        ensureGroup("FINANCE_STAFF", "/v1/finance", "/v1/vouchers", "/v1/procurement", "/v1/assets", "/api/parameters");
        ensureGroup("HR_STAFF", "/v1/hr", "/api/parameters", "/v1/assets", "/v1/finance", "/v1/lecturer-portal");
        ensureGroup("ACADEMIC_STAFF", "/api/v1/curriculum", "/api/v1/admissions", "/v1/student-portal",
                "/v1/library", "/v1/hostel", "/v1/assets", "/v1/lecturer-portal");
        ensureGroup("FLEET_OFFICER", "/api/fleet", "/v1/assets", "/v1/finance", "/api/parameters");
        ensureGroup("PROCUREMENT_STAFF", "/v1/procurement", "/v1/vouchers", "/v1/finance", "/v1/assets");
        ensureGroup("IT_STAFF", "/v1/system-modules", "/v1/access-control", "/api/ai", "/v1/user");
        ensureGroup("LIBRARY_STAFF", "/v1/library", "/v1/assets");
        ensureGroup("PROPERTY_STAFF", "/v1/property-management", "/v1/assets", "/v1/finance");
        ensureGroup("STUDENT", "/v1/student-portal", "/v1/hostel", "/v1/library",
                "/api/v1/admissions", "/api/v1/curriculum", "/api/parameters");
        ensureGroup("ADMIN", "/v1/finance", "/v1/vouchers", "/v1/procurement", "/v1/assets", "/v1/hr",
                "/api/v1/curriculum", "/api/v1/admissions", "/v1/student-portal", "/v1/hostel", "/v1/library",
                "/v1/property-management", "/api/fleet", "/api/parameters", "/v1/user", "/v1/groups",
                "/v1/access-control", "/v1/system-modules", "/api/ai");

        var costCenters = costCenterRepository.findByDeletedFalseOrderByCodeAsc();
        costCenters.stream()
                .filter(c -> c.getCode() != null && c.getCode().equalsIgnoreCase("CC-FIN-GL"))
                .findFirst()
                .ifPresentOrElse(context::setMainCostCenter, () -> {
                    if (!costCenters.isEmpty()) {
                        context.setMainCostCenter(costCenters.get(0));
                    }
                });
    }

    private Campus ensureCampus(String code, String name, String city) {
        return campusRepository.findAll().stream()
                .filter(c -> !c.isDeleted() && c.getCode() != null && c.getCode().equalsIgnoreCase(code))
                .findFirst()
                .orElseGet(() -> {
                    Campus campus = new Campus();
                    campus.setCode(code);
                    campus.setName(name);
                    campus.setCity(city);
                    campus.setCountry("Zimbabwe");
                    campus.setAddress(name + ", " + city);
                    return campusRepository.save(campus);
                });
    }

    private AssetLocation ensureLocation(Campus campus, String code, String name) {
        return assetConfigurationService.listLocations().stream()
                .filter(l -> l.getCode() != null && l.getCode().equalsIgnoreCase(code))
                .findFirst()
                .orElseGet(() -> assetConfigurationService.createLocation(
                        new AssetLocationCommand(code, name, "Campus", "Seeded location for " + campus.getName(), campus.getId())));
    }

    private void ensureGroup(String name, String... pathPrefixes) {
        UserGroup group = groupRepository.findByName(name).orElse(null);
        if (group == null) {
            group = new UserGroup();
            group.setName(name);
        }
        List<Route> routes = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        if (group.getRoute() != null) {
            for (Route route : group.getRoute()) {
                if (route.getId() != null && seen.add(route.getId())) {
                    routes.add(route);
                }
            }
        }
        List<String> prefixes = new ArrayList<>();
        prefixes.add("/v1/access-control/functions");
        prefixes.add("/v1/system-modules/visibility");
        prefixes.add("/v1/user/my-profile");
        prefixes.add("/v1/user/update-my-account");
        prefixes.add("/v1/events");
        prefixes.addAll(List.of(pathPrefixes));
        List<Route> allRoutes = routeRepository.findAll();
        allRoutes.sort(Comparator.comparing(Route::getId));
        for (String prefix : prefixes) {
            for (Route route : allRoutes) {
                if (route.getPath() != null && route.getPath().startsWith(prefix)
                        && route.getId() != null && seen.add(route.getId())) {
                    routes.add(route);
                }
            }
        }
        group.setRoute(routes);
        context.getGroups().put(name, groupRepository.save(group));
    }
}
