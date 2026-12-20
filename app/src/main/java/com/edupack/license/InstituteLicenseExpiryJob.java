package com.edupack.license;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InstituteLicenseExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(InstituteLicenseExpiryJob.class);
    private final InstituteLicenseService licenseService;

    @Scheduled(cron = "0 0 2 * * ?")
    public void refreshInstituteLicenseStatuses() {
        try {
            int updated = licenseService.verifyAllAndRefreshStatuses();
            log.info("Institute license expiry job completed; {} status change(s).", updated);
        } catch (Exception ex) {
            log.warn("Institute license expiry job failed: {}", ex.getMessage());
        }
    }
}
