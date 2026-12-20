package com.edupack.license;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class InstituteLicenseService {

    private static final int RENEWAL_WARNING_DAYS = 30;

    private final InstituteLicenseRepository repository;
    private final InstituteLicenseVerificationRepository verificationRepository;
    private final JdbcTemplate jdbcTemplate;

    @Value("${edupack.license.verification-url:http://127.0.0.1:8181/v1/license-server/verify}")
    private String defaultVerificationUrl;

    @Value("${edupack.license.offline-grace-hours:72}")
    private int defaultOfflineGraceHours;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list() {
        return repository.findByDeletedFalseOrderByIdDesc().stream().map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(Long id) {
        return view(require(id));
    }

    @Transactional
    public Map<String, Object> create(InstituteLicense input) {
        validate(input);
        InstituteLicense license = new InstituteLicense();
        apply(license, input);
        license.setDeleted(false);
        license.setActive(true);
        recalculate(license);
        license = repository.save(license);
        return view(license);
    }

    @Transactional
    public Map<String, Object> update(Long id, InstituteLicense input) {
        InstituteLicense license = require(id);
        validate(input);
        apply(license, input);
        recalculate(license);
        return view(repository.save(license));
    }

    @Transactional
    public Map<String, Object> delete(Long id) {
        InstituteLicense license = require(id);
        license.setDeleted(true);
        license.setActive(false);
        repository.save(license);
        return Map.of("message", "Institute license removed");
    }

    @Transactional
    public Map<String, Object> verify(Long id) {
        InstituteLicense license = require(id);
        return verifyInternal(license);
    }

    @Transactional
    public Map<String, Object> verifyByKey(String licenseKey, String instituteCode) {
        InstituteLicense license = repository.findByLicenseKeyIgnoreCaseAndDeletedFalse(licenseKey)
                .orElseThrow(() -> new RecordNotFoundException("License key not found"));
        if (instituteCode != null && !instituteCode.isBlank() && license.getInstituteCode() != null
                && !instituteCode.equalsIgnoreCase(license.getInstituteCode())) {
            throw new InvalidRequestException("License key does not belong to institute " + instituteCode);
        }
        return verifyInternal(license);
    }

    @Transactional
    public int verifyAllAndRefreshStatuses() {
        List<InstituteLicense> licenses = repository.findByDeletedFalseOrderByIdDesc();
        int updated = 0;
        for (InstituteLicense license : licenses) {
            String before = license.getStatus();
            recalculate(license);
            if (!String.valueOf(before).equals(license.getStatus())) {
                updated++;
            }
            repository.save(license);
        }
        return updated;
    }

    @Transactional(readOnly = true)
    public List<InstituteLicenseVerification> verificationLog(Long licenseId) {
        return verificationRepository.findByLicenseIdOrderByVerifiedAtDescIdDesc(licenseId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> summary() {
        List<InstituteLicense> licenses = repository.findByDeletedFalseOrderByIdDesc();
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (InstituteLicense license : licenses) {
            byStatus.merge(license.getStatus() == null ? "UNKNOWN" : license.getStatus(), 1L, Long::sum);
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("totalLicenses", licenses.size());
        map.put("active", byStatus.getOrDefault("ACTIVE", 0L));
        map.put("expiringSoon", byStatus.getOrDefault("EXPIRING_SOON", 0L));
        map.put("grace", byStatus.getOrDefault("GRACE", 0L));
        map.put("expired", byStatus.getOrDefault("EXPIRED", 0L));
        map.put("byStatus", byStatus);
        map.put("verificationEndpoint", defaultVerificationUrl);
        return map;
    }

    private Map<String, Object> verifyInternal(InstituteLicense license) {
        String previousStatus = license.getStatus();
        recalculate(license);
        String source = "LOCAL";
        String remoteRef = null;
        String message = "License status verified locally: " + license.getStatus();
        String endpoint = license.getVerificationEndpoint() != null && !license.getVerificationEndpoint().isBlank()
                ? license.getVerificationEndpoint() : defaultVerificationUrl;
        if (endpoint != null && !endpoint.isBlank()) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                String body = mapper.writeValueAsString(Map.of(
                        "licenseKey", license.getLicenseKey(),
                        "instituteCode", license.getInstituteCode() == null ? "" : license.getInstituteCode(),
                        "instituteId", license.getInstituteId()));
                HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                        .timeout(Duration.ofSeconds(8))
                        .header("Content-Type", "application/json")
                        .header("Accept", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();
                HttpResponse<String> response = HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(5)).build()
                        .send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() >= 200 && response.statusCode() < 300 && response.body() != null) {
                    JsonNode node = mapper.readTree(response.body());
                    if (node.hasNonNull("status")) {
                        license.setStatus(node.get("status").asText());
                    }
                    if (node.hasNonNull("expiresDate")) {
                        try { license.setExpiresDate(LocalDate.parse(node.get("expiresDate").asText().substring(0, 10))); } catch (Exception ignored) {}
                    }
                    remoteRef = node.hasNonNull("reference") ? node.get("reference").asText() : null;
                    message = node.hasNonNull("message") ? node.get("message").asText()
                            : "Verified online with Edupack license server";
                    source = "ONLINE";
                } else {
                    source = "OFFLINE_CACHE";
                    message = "Edupack license server returned HTTP " + response.statusCode() + "; using cached local license";
                }
            } catch (Exception ex) {
                source = "OFFLINE_CACHE";
                message = "Edupack license server unreachable (" + ex.getMessage() + "); using cached local license";
            }
        }
        license.setLastVerifiedAt(LocalDateTime.now());
        license.setLastVerificationSource(source);
        license.setLastVerificationMessage(message);
        license = repository.save(license);

        InstituteLicenseVerification log = new InstituteLicenseVerification();
        log.setLicenseId(license.getId());
        log.setInstituteId(license.getInstituteId());
        log.setVerifiedAt(LocalDateTime.now());
        log.setVerificationSource(source);
        log.setPreviousStatus(previousStatus);
        log.setNewStatus(license.getStatus());
        log.setMessage(message);
        log.setRemoteReference(remoteRef);
        verificationRepository.save(log);
        Map<String, Object> result = view(license);
        result.put("verificationMessage", message);
        return result;
    }

    private void apply(InstituteLicense license, InstituteLicense input) {
        license.setInstituteId(input.getInstituteId());
        license.setInstituteCode(input.getInstituteCode());
        license.setInstituteName(input.getInstituteName());
        if (license.getInstituteName() == null && input.getInstituteId() != null) {
            try {
                license.setInstituteName(jdbcTemplate.queryForObject(
                        "select name from institute where id = ?", String.class, input.getInstituteId()));
            } catch (Exception ignored) {
            }
        }
        license.setCountryCode(input.getCountryCode());
        license.setLicenseKey(input.getLicenseKey().trim());
        license.setLicenseType(input.getLicenseType() == null ? "STANDARD" : input.getLicenseType());
        license.setIssuedTo(input.getIssuedTo());
        license.setIssuedDate(input.getIssuedDate() == null ? LocalDate.now() : input.getIssuedDate());
        license.setExpiresDate(input.getExpiresDate());
        license.setGraceDays(input.getGraceDays() == null ? 14 : Math.max(0, input.getGraceDays()));
        license.setMaxUsers(input.getMaxUsers());
        license.setMaxCampuses(input.getMaxCampuses());
        license.setStatus(input.getStatus() == null ? "ACTIVE" : input.getStatus());
        license.setVerificationEndpoint(input.getVerificationEndpoint());
        license.setOfflineGraceHours(input.getOfflineGraceHours() == null ? defaultOfflineGraceHours : input.getOfflineGraceHours());
        license.setNotes(input.getNotes());
    }

    private void validate(InstituteLicense input) {
        if (input == null || input.getInstituteId() == null) {
            throw new InvalidRequestException("instituteId is required");
        }
        if (input.getLicenseKey() == null || input.getLicenseKey().isBlank()) {
            throw new InvalidRequestException("licenseKey is required");
        }
    }

    private void recalculate(InstituteLicense license) {
        LocalDate expiry = license.getExpiresDate();
        if (expiry == null) {
            license.setStatus("UNLICENSED");
            return;
        }
        long days = ChronoUnit.DAYS.between(LocalDate.now(), expiry);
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

    private Map<String, Object> view(InstituteLicense l) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", l.getId());
        map.put("instituteId", l.getInstituteId());
        map.put("instituteCode", l.getInstituteCode());
        map.put("instituteName", l.getInstituteName());
        map.put("countryCode", l.getCountryCode());
        map.put("licenseKey", mask(l.getLicenseKey()));
        map.put("licenseType", l.getLicenseType());
        map.put("issuedTo", l.getIssuedTo());
        map.put("issuedDate", l.getIssuedDate());
        map.put("expiresDate", l.getExpiresDate());
        map.put("graceDays", l.getGraceDays());
        map.put("maxUsers", l.getMaxUsers());
        map.put("maxCampuses", l.getMaxCampuses());
        map.put("status", l.getStatus());
        map.put("daysRemaining", l.getExpiresDate() == null ? 0 : ChronoUnit.DAYS.between(LocalDate.now(), l.getExpiresDate()));
        map.put("renewalRequired", !"ACTIVE".equals(l.getStatus()));
        map.put("lastVerifiedAt", l.getLastVerifiedAt());
        map.put("lastVerificationSource", l.getLastVerificationSource());
        map.put("lastVerificationMessage", l.getLastVerificationMessage());
        map.put("verificationEndpoint", l.getVerificationEndpoint());
        map.put("offlineGraceHours", l.getOfflineGraceHours());
        map.put("notes", l.getNotes());
        return map;
    }

    private InstituteLicense require(Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Institute license not found: " + id));
    }

    private String mask(String key) {
        if (key == null || key.isBlank()) return null;
        if (key.length() <= 8) return "****";
        return key.substring(0, 4) + "****" + key.substring(key.length() - 4);
    }
}
