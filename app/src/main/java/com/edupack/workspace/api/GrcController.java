package com.edupack.workspace.api;

import com.edupack.workspace.models.GrcComplianceRequirement;
import com.edupack.workspace.models.GrcRisk;
import com.edupack.workspace.repositories.GrcComplianceRepository;
import com.edupack.workspace.repositories.GrcRiskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v1/grc")
@RequiredArgsConstructor
public class GrcController {

    private final GrcRiskRepository riskRepository;
    private final GrcComplianceRepository complianceRepository;

    @GetMapping("/risks")
    public List<GrcRisk> risks() {
        return riskRepository.findByDeletedFalseOrderByIdDesc();
    }

    @PostMapping("/risks")
    @Transactional
    public GrcRisk createRisk(@RequestBody GrcRisk input) {
        String code = trim(input.getRiskCode());
        if (code == null) throw new IllegalArgumentException("Risk code is required");
        if (riskRepository.existsByRiskCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("A risk with this code already exists");
        }
        input.setId(null);
        input.setRiskCode(code);
        input.setActive(true);
        input.setDeleted(false);
        input.setRiskScore(score(input.getLikelihood(), input.getImpact()));
        return riskRepository.save(input);
    }

    @PutMapping("/risks/{id}")
    @Transactional
    public GrcRisk updateRisk(@PathVariable Long id, @RequestBody GrcRisk input) {
        GrcRisk existing = riskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found"));
        String code = trim(input.getRiskCode());
        if (code == null) throw new IllegalArgumentException("Risk code is required");
        if (riskRepository.existsByRiskCodeIgnoreCaseAndIdIsNot(code, id)) {
            throw new IllegalArgumentException("A risk with this code already exists");
        }
        input.setId(existing.getId());
        input.setRiskCode(code);
        input.setDeleted(existing.isDeleted());
        input.setRiskScore(score(input.getLikelihood(), input.getImpact()));
        return riskRepository.save(input);
    }

    @DeleteMapping("/risks/{id}")
    @Transactional
    public void deleteRisk(@PathVariable Long id) {
        GrcRisk existing = riskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found"));
        existing.setDeleted(true);
        existing.setActive(false);
        riskRepository.save(existing);
    }

    @GetMapping("/compliance")
    public List<GrcComplianceRequirement> compliance() {
        return complianceRepository.findByDeletedFalseOrderByIdDesc();
    }

    @PostMapping("/compliance")
    @Transactional
    public GrcComplianceRequirement createCompliance(@RequestBody GrcComplianceRequirement input) {
        String code = trim(input.getRequirementCode());
        if (code == null) throw new IllegalArgumentException("Requirement code is required");
        if (complianceRepository.existsByRequirementCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("A compliance requirement with this code already exists");
        }
        input.setId(null);
        input.setRequirementCode(code);
        input.setActive(true);
        input.setDeleted(false);
        return complianceRepository.save(input);
    }

    @PutMapping("/compliance/{id}")
    @Transactional
    public GrcComplianceRequirement updateCompliance(@PathVariable Long id,
                                                     @RequestBody GrcComplianceRequirement input) {
        GrcComplianceRequirement existing = complianceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Compliance requirement not found"));
        String code = trim(input.getRequirementCode());
        if (code == null) throw new IllegalArgumentException("Requirement code is required");
        if (complianceRepository.existsByRequirementCodeIgnoreCaseAndIdIsNot(code, id)) {
            throw new IllegalArgumentException("A compliance requirement with this code already exists");
        }
        input.setId(existing.getId());
        input.setRequirementCode(code);
        input.setDeleted(existing.isDeleted());
        return complianceRepository.save(input);
    }

    @DeleteMapping("/compliance/{id}")
    @Transactional
    public void deleteCompliance(@PathVariable Long id) {
        GrcComplianceRequirement existing = complianceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Compliance requirement not found"));
        existing.setDeleted(true);
        existing.setActive(false);
        complianceRepository.save(existing);
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        List<GrcRisk> risks = riskRepository.findByDeletedFalseOrderByIdDesc();
        List<GrcComplianceRequirement> requirements = complianceRepository.findByDeletedFalseOrderByIdDesc();

        Map<String, Long> risksByStatus = risks.stream()
                .collect(Collectors.groupingBy(
                        risk -> value(risk.getStatus(), "OPEN"),
                        LinkedHashMap::new,
                        Collectors.counting()));
        Map<String, Long> complianceByStatus = requirements.stream()
                .collect(Collectors.groupingBy(
                        requirement -> value(requirement.getStatus(), "PENDING"),
                        LinkedHashMap::new,
                        Collectors.counting()));

        long highRisks = risks.stream()
                .filter(risk -> risk.getRiskScore() != null && risk.getRiskScore() >= 12)
                .count();
        long overdueRisks = risks.stream()
                .filter(risk -> risk.getDueDate() != null
                        && risk.getDueDate().isBefore(LocalDate.now())
                        && !"CLOSED".equalsIgnoreCase(value(risk.getStatus(), "")))
                .count();
        long overdueCompliance = requirements.stream()
                .filter(item -> item.getDueDate() != null
                        && item.getDueDate().isBefore(LocalDate.now())
                        && !"COMPLIANT".equalsIgnoreCase(value(item.getStatus(), "")))
                .count();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("totalRisks", risks.size());
        payload.put("openRisks", risks.stream()
                .filter(risk -> !"CLOSED".equalsIgnoreCase(value(risk.getStatus(), "")))
                .count());
        payload.put("highRisks", highRisks);
        payload.put("overdueRisks", overdueRisks);
        payload.put("risksByStatus", risksByStatus);
        payload.put("risksByCategory", risks.stream()
                .collect(Collectors.groupingBy(
                        risk -> value(risk.getCategory(), "Uncategorised"),
                        LinkedHashMap::new,
                        Collectors.counting())));
        payload.put("totalRequirements", requirements.size());
        payload.put("compliantRequirements", complianceByStatus.getOrDefault("COMPLIANT", 0L));
        payload.put("pendingRequirements", complianceByStatus.getOrDefault("PENDING", 0L));
        payload.put("overdueCompliance", overdueCompliance);
        payload.put("complianceByStatus", complianceByStatus);
        return payload;
    }

    private int score(String likelihood, String impact) {
        return severity(likelihood) * severity(impact);
    }

    private int severity(String raw) {
        return switch (value(raw, "MEDIUM").toUpperCase(Locale.ROOT)) {
            case "CRITICAL" -> 4;
            case "HIGH" -> 3;
            case "LOW" -> 1;
            default -> 2;
        };
    }

    private String value(String raw, String fallback) {
        return raw == null || raw.isBlank() ? fallback : raw.trim();
    }

    private String trim(String raw) {
        String value = raw == null ? null : raw.trim();
        return value == null || value.isEmpty() ? null : value;
    }
}
