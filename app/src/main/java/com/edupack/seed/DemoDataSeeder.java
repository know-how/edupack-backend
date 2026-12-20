package com.edupack.seed;

import com.edupack.assetmanagement.services.AssetService;
import com.edupack.assetmanagement.services.commands.RunDepreciationCommand;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;

/**
 * Full-system demo data seeder. Runs once after startup (skipped when data
 * already exists) and links campaigns, students, assets, finance and operations.
 * All created users/students use password: 10Mazero!
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Order(Ordered.LOWEST_PRECEDENCE)
public class DemoDataSeeder implements ApplicationListener<ApplicationReadyEvent> {

    @Value("${edupack.demo-seed.enabled:true}")
    private boolean enabled;

    private final PlatformTransactionManager transactionManager;
    private final UserRepository userRepository;
    private final OrgPermissionSeeder orgPermissionSeeder;
    private final HrRecruitmentSeeder hrRecruitmentSeeder;
    private final CurriculumSeeder curriculumSeeder;
    private final AdmissionsSeeder admissionsSeeder;
    private final HostelSeeder hostelSeeder;
    private final FleetSeeder fleetSeeder;
    private final PropertySeeder propertySeeder;
    private final LibrarySeeder librarySeeder;
    private final ProcurementSeeder procurementSeeder;
    private final ExtendedDemoDataSeeder extendedDemoDataSeeder;
    private final AssetService assetService;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        if (!enabled) {
            return;
        }
        if (userRepository.existsByUsername(SeedContext.MARKER_USERNAME)) {
            log.info("[demo-seed] Demo data already present; running additive extended seeding.");
            extendedDemoDataSeeder.seed();
            return;
        }
        try {
            new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
                log.info("[demo-seed] Starting full-system demo seed...");
                orgPermissionSeeder.seed();
                hrRecruitmentSeeder.seed();
                curriculumSeeder.seed();
                admissionsSeeder.seed();
                hostelSeeder.seed();
                fleetSeeder.seed();
                propertySeeder.seed();
                log.info("[demo-seed] Running asset depreciation...");
                assetService.runDepreciation(new RunDepreciationCommand(LocalDate.now(), null));
                fleetSeeder.completeTransfer();
                propertySeeder.sellOldGatehouse();
                librarySeeder.seed();
                procurementSeeder.seed();
                log.info("[demo-seed] Demo data seeded successfully.");
            });
            extendedDemoDataSeeder.seed();
        } catch (RuntimeException ex) {
            log.error("[demo-seed] Demo seeding failed and was rolled back: {}", ex.getMessage(), ex);
        }
    }
}
