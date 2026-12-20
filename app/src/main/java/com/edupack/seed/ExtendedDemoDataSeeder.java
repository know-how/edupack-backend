package com.edupack.seed;

import com.edupack.usermanager.accesscontrol.accessRoutes.dao.RouteRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.Route;
import com.edupack.usermanager.accesscontrol.accessRoutes.service.ModulePermissionSyncService;
import com.edupack.usermanager.group.Models.UserGroup;
import com.edupack.usermanager.group.Repositories.GroupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExtendedDemoDataSeeder {

    private final PlatformTransactionManager transactionManager;
    private final AcademicDemoSeeder academicDemoSeeder;
    private final FinanceDemoSeeder financeDemoSeeder;
    private final WorkspaceDemoSeeder workspaceDemoSeeder;
    private final InventoryDemoSeeder inventoryDemoSeeder;
    private final CampusOperationsSeeder campusOperationsSeeder;
    private final OnboardingDemoSeeder onboardingDemoSeeder;
    private final PayrollDemoSeeder payrollDemoSeeder;
    private final LmsDemoSeeder lmsDemoSeeder;
    private final ParametersLicenseDemoSeeder parametersLicenseDemoSeeder;
    private final HolidayTypeSeeder holidayTypeSeeder;
    private final EventManagementSeeder eventManagementSeeder;
    private final ExamBoardDemoSeeder examBoardDemoSeeder;
    private final GroupRepository groupRepository;
    private final RouteRepository routeRepository;
    private final ModulePermissionSyncService permissionSyncService;

    public void seed() {
        runIsolated("permission sync", () -> permissionSyncService.sync());
        runIsolated("lookup permissions", this::grantLookupPermissions);
        runIsolated("audit and document permissions", this::grantAuditAndDocumentPermissions);
        runIsolated("academic extras", () -> {
            academicDemoSeeder.seed();
            grantRecruitmentPermissions();
        });
        runIsolated("finance extras", financeDemoSeeder::seed);
        runIsolated("workspace extras", workspaceDemoSeeder::seed);
        runIsolated("inventory extras", inventoryDemoSeeder::seed);
        runIsolated("campus operations extras", campusOperationsSeeder::seed);
        runIsolated("onboarding extras", () -> {
            onboardingDemoSeeder.seed();
            grantRecruitmentPermissions();
        });
        runIsolated("payroll and lecturer extras", payrollDemoSeeder::seed);
        runIsolated("lms extras", () -> {
            lmsDemoSeeder.seed();
            grantLmsPermissions();
        });
        runIsolated("parameters and license extras", () -> {
            holidayTypeSeeder.seed();
            parametersLicenseDemoSeeder.seed();
        });
        runIsolated("event management extras", () -> {
            eventManagementSeeder.seed();
            grantEventPermissions();
        });
        runIsolated("exam and examination board extras", examBoardDemoSeeder::seed);
    }

    private void grantLmsPermissions() {
        List<Route> lmsRoutes = routeRepository.findAll().stream()
                .filter(r -> r.getPath() != null && (r.getPath().startsWith("/v1/lecturer-portal")
                        || r.getPath().startsWith("/v1/student-portal")))
                .toList();
        if (lmsRoutes.isEmpty()) {
            return;
        }
        for (String groupName : new String[]{"ADMIN", "ACADEMIC_STAFF", "HR_STAFF", "STUDENT"}) {
            groupRepository.findByName(groupName).ifPresent(group -> {
                List<Route> routes = new ArrayList<>(group.getRoute() == null ? List.of() : group.getRoute());
                Set<Long> ids = new HashSet<>();
                for (Route r : routes) {
                    if (r.getId() != null) ids.add(r.getId());
                }
                boolean changed = false;
                for (Route r : lmsRoutes) {
                    if (r.getId() != null && ids.add(r.getId())) {
                        routes.add(r);
                        changed = true;
                    }
                }
                if (changed) {
                    group.setRoute(routes);
                    groupRepository.save(group);
                    log.info("[demo-seed] Granted {} portal route(s) to {}", lmsRoutes.size(), groupName);
                }
            });
        }
    }

    private void grantEventPermissions() {
        List<Route> eventRoutes = routeRepository.findAll().stream()
                .filter(r -> r.getPath() != null && r.getPath().startsWith("/v1/events"))
                .toList();
        if (eventRoutes.isEmpty()) {
            return;
        }
        for (UserGroup group : groupRepository.findAll()) {
            if (group.isDeleted()) {
                continue;
            }
            List<Route> routes = new ArrayList<>(group.getRoute() == null ? List.of() : group.getRoute());
            Set<Long> ids = new HashSet<>();
            for (Route r : routes) {
                if (r.getId() != null) {
                    ids.add(r.getId());
                }
            }
            boolean changed = false;
            for (Route r : eventRoutes) {
                if (r.getId() != null && ids.add(r.getId())) {
                    routes.add(r);
                    changed = true;
                }
            }
            if (changed) {
                group.setRoute(routes);
                groupRepository.save(group);
            }
        }
        log.info("[demo-seed] Granted {} event route(s) to all user groups", eventRoutes.size());
    }

    private void runIsolated(String label, Runnable action) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        try {
            template.executeWithoutResult(status -> action.run());
        } catch (RuntimeException ex) {
            log.error("[demo-seed] Extended seeding failed for {}: {}", label, ex.getMessage(), ex);
        }
    }

    private void grantLookupPermissions() {
        List<Route> lookupRoutes = routeRepository.findAll().stream()
                .filter(r -> r.getPath() != null && (r.getPath().contains("/lookup")
                        || r.getPath().startsWith("/v1/settings/lookup")))
                .toList();
        if (lookupRoutes.isEmpty()) return;
        for (UserGroup group : groupRepository.findAll()) {
            if (group.isDeleted()) continue;
            List<Route> routes = new ArrayList<>(group.getRoute() == null ? List.of() : group.getRoute());
            Set<Long> ids = new HashSet<>();
            for (Route r : routes) if (r.getId() != null) ids.add(r.getId());
            boolean changed = false;
            for (Route r : lookupRoutes) {
                if (r.getId() != null && ids.add(r.getId())) { routes.add(r); changed = true; }
            }
            if (changed) {
                group.setRoute(routes);
                groupRepository.save(group);
            }
        }
        log.info("[demo-seed] Granted {} lookup route(s) to all user groups", lookupRoutes.size());
    }

    private void grantAuditAndDocumentPermissions() {
        List<Route> routes = routeRepository.findAll().stream()
                .filter(r -> r.getPath() != null && (r.getPath().startsWith("/v1/documents")
                        || r.getPath().startsWith("/v1/security/audit")
                        || r.getPath().startsWith("/v1/security/password-change-requests")))
                .toList();
        if (routes.isEmpty()) return;
        record Grant(String group, List<Route> routes) {}
        List<Grant> grants = List.of(
                new Grant("ADMIN", routes),
                new Grant("HR_STAFF", routes),
                new Grant("ACADEMIC_STAFF", routes),
                new Grant("IT_STAFF", routes.stream()
                        .filter(r -> r.getPath().startsWith("/v1/security/audit")
                                || r.getPath().startsWith("/v1/security/password-change-requests")).toList())
        );
        for (Grant grant : grants) {
            if (grant.routes().isEmpty()) continue;
            groupRepository.findByName(grant.group()).ifPresent(group -> {
                List<Route> existing = new ArrayList<>(group.getRoute() == null ? List.of() : group.getRoute());
                Set<Long> ids = new HashSet<>();
                for (Route r : existing) if (r.getId() != null) ids.add(r.getId());
                boolean changed = false;
                for (Route r : grant.routes()) {
                    if (r.getId() != null && ids.add(r.getId())) { existing.add(r); changed = true; }
                }
                if (changed) {
                    group.setRoute(existing);
                    groupRepository.save(group);
                    log.info("[demo-seed] Granted {} audit/document route(s) to {}", grant.routes().size(), grant.group());
                }
            });
        }
    }

    private void grantRecruitmentPermissions() {
        List<Route> allRoutes = routeRepository.findAll();
        List<Route> recruitmentRoutes = allRoutes.stream()
                .filter(r -> r.getPath() != null
                        && (r.getPath().startsWith("/v1/hr/recruitment/selection-schemes")
                        || r.getPath().startsWith("/v1/hr/recruitment/set-applicant-approval-stage-priority")
                        || r.getPath().startsWith("/v1/hr/employee-profile")
                        || r.getPath().startsWith("/v1/hr/onboarding")))
                .toList();
        if (recruitmentRoutes.isEmpty()) {
            return;
        }
        for (String groupName : new String[]{"ADMIN", "HR_STAFF"}) {
            groupRepository.findByName(groupName).ifPresent(group -> {
                List<Route> routes = new ArrayList<>(group.getRoute() == null ? List.of() : group.getRoute());
                Set<Long> ids = new HashSet<>();
                for (Route r : routes) {
                    if (r.getId() != null) {
                        ids.add(r.getId());
                    }
                }
                boolean changed = false;
                for (Route r : recruitmentRoutes) {
                    if (r.getId() != null && ids.add(r.getId())) {
                        routes.add(r);
                        changed = true;
                    }
                }
                if (changed) {
                    group.setRoute(routes);
                    groupRepository.save(group);
                    log.info("[demo-seed] Granted {} recruitment route(s) to {}", recruitmentRoutes.size(), groupName);
                }
            });
        }
    }
}
