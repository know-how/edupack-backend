package com.edupack.license;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Central Edupack license server endpoints used for online verification of
 * institute subscription keys and for issuing/renewing licenses.
 */
@RestController
@RequestMapping("/v1/license-server")
@RequiredArgsConstructor
public class LicenseServerController {

    private final LicenseIssuanceRepository repository;

    @PostMapping("/verify")
    @Transactional(readOnly = true)
    public Map<String, Object> verify(@RequestBody Map<String, Object> body) {
        String key = body == null || body.get("licenseKey") == null ? "" : String.valueOf(body.get("licenseKey")).trim();
        Map<String, Object> response = new LinkedHashMap<>();
        LicenseIssuance issuance = repository.findByLicenseKeyIgnoreCaseAndDeletedFalse(key).orElse(null);
        if (issuance == null) {
            response.put("valid", false);
            response.put("status", "INVALID");
            response.put("message", "License key is not registered with Edupack license server");
            return response;
        }
        String instituteCode = body.get("instituteCode") == null ? null : String.valueOf(body.get("instituteCode"));
        if (instituteCode != null && !instituteCode.isBlank() && issuance.getInstituteCode() != null
                && !issuance.getInstituteCode().equalsIgnoreCase(instituteCode)) {
            response.put("valid", false);
            response.put("status", "INVALID");
            response.put("message", "License key does not belong to institute " + instituteCode);
            return response;
        }
        String status = computeStatus(issuance);
        issuance.setStatus(status);
        long days = issuance.getExpiresDate() == null ? 0 : ChronoUnit.DAYS.between(LocalDate.now(), issuance.getExpiresDate());
        response.put("valid", !"EXPIRED".equals(status) && !"UNLICENSED".equals(status));
        response.put("status", status);
        response.put("expiresDate", issuance.getExpiresDate() == null ? null : issuance.getExpiresDate().toString());
        response.put("issuedTo", issuance.getIssuedTo());
        response.put("licenseType", issuance.getLicenseType());
        response.put("daysRemaining", days);
        response.put("reference", "EDUPACK-LIC-" + issuance.getId());
        response.put("message", "License " + status.toLowerCase(Locale.ROOT) + " on Edupack license server (" + days + " day(s) remaining)");
        return response;
    }

    @PostMapping("/issue")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Transactional
    public Map<String, Object> issue(@RequestBody Map<String, Object> body) {
        String key = body == null || body.get("licenseKey") == null ? "" : String.valueOf(body.get("licenseKey")).trim();
        if (key.isBlank()) {
            throw new IllegalArgumentException("licenseKey is required");
        }
        LicenseIssuance issuance = repository.findByLicenseKeyIgnoreCaseAndDeletedFalse(key).orElseGet(LicenseIssuance::new);
        issuance.setLicenseKey(key);
        issuance.setLicenseType(body.get("licenseType") == null ? "STANDARD" : String.valueOf(body.get("licenseType")));
        issuance.setIssuedTo(body.get("issuedTo") == null ? null : String.valueOf(body.get("issuedTo")));
        issuance.setInstituteCode(body.get("instituteCode") == null ? null : String.valueOf(body.get("instituteCode")));
        issuance.setCountryCode(body.get("countryCode") == null ? null : String.valueOf(body.get("countryCode")));
        issuance.setIssuedDate(parseDate(body.get("issuedDate"), LocalDate.now()));
        issuance.setExpiresDate(parseDate(body.get("expiresDate"), LocalDate.now().plusYears(1)));
        issuance.setGraceDays(body.get("graceDays") == null ? 14 : ((Number) body.get("graceDays")).intValue());
        issuance.setMaxUsers(body.get("maxUsers") == null ? null : ((Number) body.get("maxUsers")).intValue());
        issuance.setMaxCampuses(body.get("maxCampuses") == null ? null : ((Number) body.get("maxCampuses")).intValue());
        issuance.setStatus(computeStatus(issuance));
        issuance.setSignature("EDUPACK::" + key + "::" + issuance.getExpiresDate());
        issuance.setNotes(body.get("notes") == null ? null : String.valueOf(body.get("notes")));
        issuance.setDeleted(false);
        issuance.setActive(true);
        issuance = repository.save(issuance);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", issuance.getId());
        map.put("licenseKey", issuance.getLicenseKey());
        map.put("status", issuance.getStatus());
        map.put("expiresDate", issuance.getExpiresDate());
        map.put("reference", "EDUPACK-LIC-" + issuance.getId());
        return map;
    }

    @GetMapping("/issuances")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Transactional(readOnly = true)
    public List<LicenseIssuance> issuances() {
        return repository.findAll();
    }

    private String computeStatus(LicenseIssuance issuance) {
        if (issuance.getExpiresDate() == null) return "UNLICENSED";
        long days = ChronoUnit.DAYS.between(LocalDate.now(), issuance.getExpiresDate());
        int grace = issuance.getGraceDays() == null ? 0 : issuance.getGraceDays();
        if (days < -grace) return "EXPIRED";
        if (days < 0) return "GRACE";
        if (days <= 30) return "EXPIRING_SOON";
        return "ACTIVE";
    }

    private LocalDate parseDate(Object value, LocalDate fallback) {
        if (value == null || String.valueOf(value).isBlank()) return fallback;
        try { return LocalDate.parse(String.valueOf(value).substring(0, 10)); } catch (Exception ex) { return fallback; }
    }
}
