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
        SecurityAuditLog log = new SecurityAuditLog();
        log.setEventType(eventType);
        log.setSeverity(severity == null ? "INFO" : severity);
        log.setUser(user);
        log.setUsername(username);
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setDetails(details);
        log.setOccurredAt(LocalDateTime.now());
        repository.save(log);
    }

    public List<SecurityAuditLog> recent(int limit) {
        int size = Math.max(1, Math.min(limit, 500));
        Pageable pageable = PageRequest.of(0, size);
        return repository.findAllByOrderByOccurredAtDesc(pageable);
    }

    public long eventsSince(LocalDateTime since) {
        return repository.countByOccurredAtAfter(since);
    }

    public long warningsSince(LocalDateTime since) {
        return repository.countBySeverityAndOccurredAtAfter("WARN", since);
    }
}
