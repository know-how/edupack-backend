package com.edupack.usermanager.accesscontrol.accessRoutes.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Keeps the permission catalogue in sync with the code on every boot.
 *
 * <p>Runs before other startup seeders (e.g. the default-role initializer) so
 * freshly synced module permissions are already present when roles and groups
 * are granted. The sync itself is idempotent — only newly discovered endpoint
 * functions are inserted.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class ModulePermissionBootstrap implements ApplicationListener<ApplicationReadyEvent> {

    private final ModulePermissionSyncService syncService;

    public ModulePermissionBootstrap(ModulePermissionSyncService syncService) {
        this.syncService = syncService;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        try {
            ModulePermissionSyncService.SyncResult result = syncService.sync();
            log.info("Module permissions bootstrapped: {} new modules, {} new routes ({} already present)",
                    result.modules(), result.routes(), result.skipped());
        } catch (Exception ex) {
            // Never block application startup: admins can re-run the sync on demand.
            log.error("Module permission bootstrap sync failed; use POST /v1/access-control/modules/sync to retry", ex);
        }
    }
}
