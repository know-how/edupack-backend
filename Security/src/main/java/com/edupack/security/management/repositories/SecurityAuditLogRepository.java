package com.edupack.security.management.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.security.management.models.SecurityAuditLog;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SecurityAuditLogRepository extends BaseDao<SecurityAuditLog> {

    List<SecurityAuditLog> findAllByOrderByOccurredAtDesc(Pageable pageable);

    long countByOccurredAtAfter(LocalDateTime since);

    long countBySeverityAndOccurredAtAfter(String severity, LocalDateTime since);

    List<SecurityAuditLog> findByOccurredAtAfterOrderByOccurredAtDesc(LocalDateTime since, Pageable pageable);

    List<SecurityAuditLog> findAllByOrderByOccurredAtDesc();

    long countByOccurredAtBetween(LocalDateTime start, LocalDateTime end);

    long countBySeverityInAndOccurredAtAfter(java.util.Collection<String> severities, LocalDateTime since);
}
