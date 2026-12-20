package com.edupack.security.management.services;

import com.edupack.security.management.models.SystemDowntime;
import com.edupack.security.management.models.SystemHealthCheck;
import com.edupack.security.management.repositories.SystemDowntimeRepository;
import com.edupack.security.management.repositories.SystemHealthCheckRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SystemHealthService {

    private static final Logger log = LoggerFactory.getLogger(SystemHealthService.class);
    private static final long CHECK_INTERVAL_SECONDS = 30;
    private static final long GAP_THRESHOLD_SECONDS = 90;

    private final SystemHealthCheckRepository healthCheckRepository;
    private final SystemDowntimeRepository downtimeRepository;
    private final DataSource dataSource;
    private final HealthMonitorService monitor;

    @PostConstruct
    @Transactional
    public void detectStartupDowntime() {
        LocalDateTime now = LocalDateTime.now();
        monitor.setServiceStartedAt(now);
        try {
            SystemHealthCheck last = healthCheckRepository.findFirstByDeletedFalseOrderByCheckedAtDesc();
            if (last != null && last.getCheckedAt() != null) {
                long gapSeconds = Duration.between(last.getCheckedAt(), now).getSeconds();
                boolean wasDown = "DOWN".equalsIgnoreCase(last.getStatus());
                if (gapSeconds > GAP_THRESHOLD_SECONDS || wasDown) {
                    closeOrCreateDowntime(last.getCheckedAt(), now, "System was offline between health checks", "STARTUP_DETECTOR");
                }
            }
            recordCheck("UP", 0, "Application started; startup downtime check completed", "STARTUP");
        } catch (Exception ex) {
            log.warn("Could not detect startup downtime: {}", ex.getMessage());
        }
    }

    @Scheduled(fixedDelayString = "${edupack.health.check-interval-ms:30000}")
    @Transactional
    public void scheduledCheck() {
        long start = System.nanoTime();
        boolean healthy = true;
        String details = "Application and database reachable";
        try {
            if (dataSource != null) {
                try (Connection connection = dataSource.getConnection()) {
                    if (!connection.isValid(2)) {
                        healthy = false;
                        details = "Database connection validation failed";
                    }
                }
            }
        } catch (Exception ex) {
            healthy = false;
            details = "Health check failed: " + ex.getMessage();
        }
        long elapsed = Math.max(0, (System.nanoTime() - start) / 1_000_000);
        try {
            monitor.record(healthy, elapsed, details);
            if (!healthy) {
                Optional<SystemDowntime> open = downtimeRepository.findFirstByResolvedFalseAndDeletedFalseOrderByStartedAtDesc();
                if (open.isEmpty()) {
                    SystemDowntime incident = new SystemDowntime();
                    incident.setStartedAt(LocalDateTime.now());
                    incident.setReason(details);
                    incident.setDetectedBy("SCHEDULER");
                    incident.setResolved(false);
                    incident.setDeleted(false);
                    incident.setActive(true);
                    downtimeRepository.save(incident);
                }
                recordCheck("DOWN", elapsed, details, "SCHEDULER");
            } else {
                closeOpenDowntime(LocalDateTime.now(), "System recovered");
                recordCheck("UP", elapsed, details, "SCHEDULER");
            }
        } catch (Exception ex) {
            log.warn("Could not persist health check: {}", ex.getMessage());
        }
    }

    private void recordCheck(String status, long responseMs, String details, String source) {
        SystemHealthCheck check = new SystemHealthCheck();
        check.setStatus(status);
        check.setCheckedAt(LocalDateTime.now());
        check.setResponseTimeMs(responseMs);
        check.setDetails(details);
        check.setSource(source);
        check.setDeleted(false);
        check.setActive(true);
        healthCheckRepository.save(check);
    }

    private void closeOpenDowntime(LocalDateTime end, String reason) {
        downtimeRepository.findFirstByResolvedFalseAndDeletedFalseOrderByStartedAtDesc().ifPresent(incident -> {
            closeIncident(incident, end, reason);
        });
    }

    private void closeIncident(SystemDowntime incident, LocalDateTime end, String reason) {
        if (incident.getStartedAt() == null) incident.setStartedAt(end);
        if (end.isBefore(incident.getStartedAt())) end = incident.getStartedAt();
        incident.setEndedAt(end);
        incident.setDurationSeconds(Math.max(1, Duration.between(incident.getStartedAt(), end).getSeconds()));
        incident.setReason(reason == null ? incident.getReason() : reason);
        incident.setResolved(true);
        downtimeRepository.save(incident);
    }

    private void closeOrCreateDowntime(LocalDateTime start, LocalDateTime end, String reason, String detectedBy) {
        Optional<SystemDowntime> open = downtimeRepository.findFirstByResolvedFalseAndDeletedFalseOrderByStartedAtDesc();
        if (open.isPresent()) {
            closeIncident(open.get(), end, reason);
            return;
        }
        SystemDowntime incident = new SystemDowntime();
        incident.setStartedAt(start);
        incident.setEndedAt(end);
        incident.setDurationSeconds(Math.max(1, Duration.between(start, end).getSeconds()));
        incident.setReason(reason);
        incident.setDetectedBy(detectedBy);
        incident.setResolved(true);
        incident.setDeleted(false);
        incident.setActive(true);
        downtimeRepository.save(incident);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> overview() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime since30 = now.minusDays(30);
        List<SystemHealthCheck> checks = healthCheckRepository.findTop500ByDeletedFalseOrderByCheckedAtDesc();
        List<SystemDowntime> downtimes = downtimeRepository.findByDeletedFalseOrderByStartedAtDesc();
        long totalDowntime30 = downtimes.stream()
                .filter(d -> d.getStartedAt() != null && d.getStartedAt().isAfter(since30))
                .mapToLong(SystemDowntime::getDurationSeconds).sum();
        long periodSeconds = 30L * 24 * 3600;
        double uptimePercent = periodSeconds <= 0 ? 100.0 : Math.max(0, Math.min(100, (periodSeconds - totalDowntime30) * 100.0 / periodSeconds));
        Map<String, Object> result = new LinkedHashMap<>(monitor.snapshot());
        result.put("status", monitor.getLastStatus());
        result.put("consecutiveHealthy", monitor.getLastStatus().equals("UP"));
        result.put("uptimePercent30d", Math.round(uptimePercent * 100.0) / 100.0);
        result.put("totalDowntimeSeconds30d", totalDowntime30);
        result.put("incidentCount30d", downtimes.stream().filter(d -> d.getStartedAt() != null && d.getStartedAt().isAfter(since30)).count());
        result.put("incidentCountTotal", downtimes.size());
        result.put("lastCheck", checks.isEmpty() ? null : checks.get(0));
        result.put("recentChecks", checks.stream().limit(50).toList());
        result.put("downtimeIncidents", downtimes.stream().limit(100).toList());
        result.put("serviceStartedAt", monitor.getServiceStartedAt());
        return result;
    }

    @Transactional(readOnly = true)
    public List<SystemHealthCheck> recentChecks() {
        return healthCheckRepository.findTop100ByDeletedFalseOrderByCheckedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<SystemDowntime> downtimeIncidents() {
        return downtimeRepository.findByDeletedFalseOrderByStartedAtDesc();
    }
}
