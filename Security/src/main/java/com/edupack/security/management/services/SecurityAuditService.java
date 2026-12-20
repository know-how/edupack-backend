package com.edupack.security.management.services;

import com.edupack.security.management.models.SecurityAuditLog;
import com.edupack.security.management.repositories.SecurityAuditLogRepository;
import com.edupack.usermanager.user.model.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SecurityAuditService {

    private final SecurityAuditLogRepository repository;

    public SecurityAuditService(SecurityAuditLogRepository repository) {
        this.repository = repository;
    }

    public void log(String eventType, String severity, User user, String username,
                    String ipAddress, String userAgent, String details) {
        log(eventType, severity, user, username, ipAddress, userAgent, details, null);
    }

    public void log(String eventType, String severity, User user, String username,
                    String ipAddress, String userAgent, String details, AuditContext context) {
        SecurityAuditLog log = new SecurityAuditLog();
        log.setEventType(eventType);
        log.setSeverity(severity == null ? "INFO" : severity);
        log.setUser(user);
        log.setUsername(username);
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setDetails(details);
        log.setOccurredAt(LocalDateTime.now());
        if (context != null) {
            log.setModule(context.module());
            log.setAction(context.action());
            log.setHttpMethod(context.httpMethod());
            log.setRequestPath(context.requestPath());
            log.setStatusCode(context.statusCode());
            log.setDurationMs(context.durationMs());
            log.setOutcome(context.outcome());
            log.setResourceId(context.resourceId());
        }
        repository.save(log);
    }

    public record AuditContext(String module, String action, String httpMethod, String requestPath,
                               Integer statusCode, Long durationMs, String outcome, String resourceId) {
    }

    public List<SecurityAuditLog> recent(int limit) {
        int size = Math.max(1, Math.min(limit, 500));
        Pageable pageable = PageRequest.of(0, size);
        return repository.findAllByOrderByOccurredAtDesc(pageable);
    }

    public List<SecurityAuditLog> allRecent() {
        return repository.findAllByOrderByOccurredAtDesc();
    }

    public List<SecurityAuditLog> since(LocalDateTime since, int limit) {
        int size = Math.max(1, Math.min(limit, 5000));
        return repository.findByOccurredAtAfterOrderByOccurredAtDesc(since, PageRequest.of(0, size));
    }

    public long eventsSince(LocalDateTime since) {
        return repository.countByOccurredAtAfter(since);
    }

    public long warningsSince(LocalDateTime since) {
        return repository.countBySeverityAndOccurredAtAfter("WARN", since);
    }

    public long errorsSince(LocalDateTime since) {
        return repository.countBySeverityInAndOccurredAtAfter(List.of("ERROR", "CRITICAL"), since);
    }
}
