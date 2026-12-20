package com.edupack.license;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/license")
@RequiredArgsConstructor
public class LicenseController {

    private final LicenseService licenseService;
    private final InstituteLicenseService instituteLicenseService;

    @GetMapping("/status")
    public Map<String, Object> status() {
        return licenseService.status();
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public Map<String, Object> activate(@RequestBody SystemLicense license) {
        return licenseService.activate(license);
    }

    @GetMapping("/institutes")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public List<Map<String, Object>> instituteLicenses() {
        return instituteLicenseService.list();
    }

    @GetMapping("/institutes/summary")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public Map<String, Object> instituteLicenseSummary() {
        return instituteLicenseService.summary();
    }

    @GetMapping("/institutes/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public Map<String, Object> instituteLicense(@PathVariable Long id) {
        return instituteLicenseService.get(id);
    }

    @PostMapping("/institutes")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public Map<String, Object> createInstituteLicense(@RequestBody InstituteLicense license) {
        return instituteLicenseService.create(license);
    }

    @PutMapping("/institutes/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public Map<String, Object> updateInstituteLicense(@PathVariable Long id, @RequestBody InstituteLicense license) {
        return instituteLicenseService.update(id, license);
    }

    @DeleteMapping("/institutes/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public Map<String, Object> deleteInstituteLicense(@PathVariable Long id) {
        return instituteLicenseService.delete(id);
    }

    @PostMapping("/institutes/{id}/verify")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public Map<String, Object> verifyInstituteLicense(@PathVariable Long id) {
        return instituteLicenseService.verify(id);
    }

    @PostMapping("/verify-key")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public Map<String, Object> verifyByKey(@RequestBody Map<String, String> body) {
        return instituteLicenseService.verifyByKey(body.get("licenseKey"), body.get("instituteCode"));
    }

    @GetMapping("/institutes/{id}/verifications")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public List<InstituteLicenseVerification> verificationLog(@PathVariable Long id) {
        return instituteLicenseService.verificationLog(id);
    }
}
