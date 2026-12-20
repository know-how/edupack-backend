package com.edupack.license;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LicenseService {

    private static final String DEFAULT_REF = "DEFAULT";
    private static final int RENEWAL_WARNING_DAYS = 30;

    private final SystemLicenseRepository repository;

    @Transactional
    public Map<String, Object> status() {
        SystemLicense license = repository.findByLicenseRefAndDeletedFalse(DEFAULT_REF)
                .orElse(null);
        if (license == null) {
            return payload(null, "UNLICENSED", 0, "No license has been activated.");
        }
        recalculate(license);
        license.setLastCheckedDate(new Date());
        repository.save(license);
        String message = switch (license.getStatus()) {
            case "EXPIRED" -> "Your Edupack license has expired. Activate a renewal key immediately.";
            case "GRACE" -> "Your Edupack license has expired and is in its grace period. Renew now.";
            case "EXPIRING_SOON" -> "Your Edupack license expires soon. Renew to avoid interruption.";
            case "UNLICENSED" -> "No license has been activated.";
            default -> "Your Edupack license is active.";
        };
        return payload(license, license.getStatus(), daysRemaining(license), message);
    }

    @Transactional
    public Map<String, Object> activate(SystemLicense input) {
        SystemLicense license = repository.findByLicenseRefAndDeletedFalse(DEFAULT_REF)
                .orElseGet(SystemLicense::new);
        license.setLicenseRef(DEFAULT_REF);
        license.setLicenseKey(trim(input.getLicenseKey()));
        license.setLicenseType(value(input.getLicenseType(), "STANDARD"));
        license.setIssuedTo(trim(input.getIssuedTo()));
        license.setIssuedDate(input.getIssuedDate() == null ? LocalDate.now() : input.getIssuedDate());
        license.setExpiresDate(input.getExpiresDate());
        license.setGraceDays(input.getGraceDays() == null ? 14 : Math.max(0, input.getGraceDays()));
        license.setMaxUsers(input.getMaxUsers());
        license.setNotes(trim(input.getNotes()));
        license.setActive(true);
        license.setDeleted(false);
        recalculate(license);
        license.setLastCheckedDate(new Date());
        repository.save(license);
        return status();
    }

    private void recalculate(SystemLicense license) {
        LocalDate expiry = license.getExpiresDate();
        if (expiry == null) {
            license.setStatus("UNLICENSED");
            return;
        }
        LocalDate today = LocalDate.now();
        long days = ChronoUnit.DAYS.between(today, expiry);
        int grace = license.getGraceDays() == null ? 0 : license.getGraceDays();
        if (days < -grace) {
            license.setStatus("EXPIRED");
        } else if (days < 0) {
            license.setStatus("GRACE");
        } else if (days <= RENEWAL_WARNING_DAYS) {
            license.setStatus("EXPIRING_SOON");
        } else {
            license.setStatus("ACTIVE");
        }
    }

    private Map<String, Object> payload(SystemLicense license, String status, long daysRemaining, String message) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("licenseRef", license == null ? DEFAULT_REF : license.getLicenseRef());
        payload.put("licenseKey", license == null ? null : mask(license.getLicenseKey()));
        payload.put("licenseType", license == null ? "UNLICENSED" : license.getLicenseType());
        payload.put("issuedTo", license == null ? null : license.getIssuedTo());
        payload.put("issuedDate", license == null ? null : license.getIssuedDate());
        payload.put("expiresDate", license == null ? null : license.getExpiresDate());
        payload.put("graceDays", license == null ? 0 : license.getGraceDays());
        payload.put("maxUsers", license == null ? null : license.getMaxUsers());
        payload.put("status", status);
        payload.put("daysRemaining", daysRemaining);
        payload.put("renewalWarningDays", RENEWAL_WARNING_DAYS);
        payload.put("renewalRequired", !"ACTIVE".equals(status));
        payload.put("message", message);
        payload.put("notes", license == null ? null : license.getNotes());
        payload.put("lastCheckedDate", license == null ? null : license.getLastCheckedDate());
        return payload;
    }

    private long daysRemaining(SystemLicense license) {
        return license.getExpiresDate() == null
                ? 0
                : ChronoUnit.DAYS.between(LocalDate.now(), license.getExpiresDate());
    }

    private String mask(String key) {
        if (key == null || key.isBlank()) return null;
        if (key.length() <= 8) return "****";
        return key.substring(0, 4) + "****" + key.substring(key.length() - 4);
    }

    private String value(String value, String fallback) {
        String trimmed = trim(value);
        return trimmed == null ? fallback : trimmed;
    }

    private String trim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
