package com.edupack.security.management.api;

import com.edupack.security.management.models.SecurityAuditLog;
import com.edupack.security.management.services.SecurityAuditService;
import com.edupack.security.management.services.SystemHealthService;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import java.security.Principal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@Tag(name = "Audit & System Health")
@RequestMapping("/v1/security/audit")
@RequiredArgsConstructor
public class AuditMonitorController {

    private final SecurityAuditService auditService;
    private final SystemHealthService healthService;
    private final UserRepository userRepository;

    @GetMapping("/logs")
    @Operation(summary = "Search the enterprise audit trail")
    public List<SecurityAuditLog> logs(@RequestParam(defaultValue = "1000") int limit,
                                       Principal principal,
                                       @RequestParam(required = false) String module,
                                       @RequestParam(required = false) String severity,
                                       @RequestParam(required = false) String outcome,
                                       @RequestParam(required = false) String query) {
        requireAuditor(principal);
        int size = Math.max(1, Math.min(limit, 5000));
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return auditService.allRecent().stream()
                .filter(log -> module == null || module.isBlank() || (log.getModule() != null && log.getModule().equalsIgnoreCase(module)))
                .filter(log -> severity == null || severity.isBlank() || severity.equalsIgnoreCase(log.getSeverity()))
                .filter(log -> outcome == null || outcome.isBlank() || outcome.equalsIgnoreCase(log.getOutcome()))
                .filter(log -> q.isEmpty()
                        || contains(log.getUsername(), q) || contains(log.getEventType(), q)
                        || contains(log.getDetails(), q) || contains(log.getRequestPath(), q)
                        || contains(log.getModule(), q) || contains(log.getAction(), q)
                        || contains(log.getIpAddress(), q))
                .limit(size)
                .toList();
    }

    @GetMapping("/summary")
    @Operation(summary = "Audit and system health summary metrics")
    public Map<String, Object> summary(Principal principal) {
        requireAuditor(principal);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime since24 = now.minusHours(24);
        List<SecurityAuditLog> all = auditService.allRecent();
        long events24h = auditService.eventsSince(since24);
        long warnings24h = auditService.warningsSince(since24);
        long errors24h = auditService.errorsSince(since24);
        long failed24h = all.stream().filter(l -> l.getOccurredAt() != null && l.getOccurredAt().isAfter(since24)
                && ("FAILED".equalsIgnoreCase(l.getOutcome()) || "REJECTED".equalsIgnoreCase(l.getOutcome()))).count();
        Map<String, Object> health = healthService.overview();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalEvents", all.size());
        result.put("events24h", events24h);
        result.put("warnings24h", warnings24h);
        result.put("errors24h", errors24h);
        result.put("failedActions24h", failed24h);
        result.put("lastEventAt", all.isEmpty() ? null : all.get(0).getOccurredAt());
        result.put("health", health);
        result.put("healthStatus", health.get("status"));
        result.put("uptimePercent30d", health.get("uptimePercent30d"));
        result.put("totalDowntimeSeconds30d", health.get("totalDowntimeSeconds30d"));
        result.put("incidentCount30d", health.get("incidentCount30d"));
        return result;
    }

    @GetMapping("/health")
    @Operation(summary = "System health checks, uptime and downtime incidents")
    public Map<String, Object> health(Principal principal) {
        requireAuditor(principal);
        return healthService.overview();
    }

    @GetMapping("/health/checks")
    public List<?> healthChecks(Principal principal) {
        requireAuditor(principal);
        return healthService.recentChecks();
    }

    @GetMapping("/health/downtime")
    public List<?> downtime(Principal principal) {
        requireAuditor(principal);
        return healthService.downtimeIncidents();
    }

    private void requireAuditor(Principal principal) {
        if (principal == null) throw new AccessDeniedException("Authentication is required");
        User user = userRepository.findByUsername(principal.getName()).orElse(null);
        boolean allowed = user != null && user.getUserGroups() != null && user.getUserGroups().stream()
                .anyMatch(group -> group.getName() != null
                        && (group.getName().equalsIgnoreCase("ADMIN") || group.getName().equalsIgnoreCase("IT_STAFF")));
        if (!allowed) throw new AccessDeniedException("Only IT personnel or administrators can view audit records");
    }

    private boolean contains(String value, String q) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(q);
    }
}
