package com.edupack.security.management.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.security.management.models.SystemHealthCheck;

import java.util.List;

public interface SystemHealthCheckRepository extends BaseDao<SystemHealthCheck> {
    List<SystemHealthCheck> findTop100ByDeletedFalseOrderByCheckedAtDesc();
    List<SystemHealthCheck> findTop500ByDeletedFalseOrderByCheckedAtDesc();
    SystemHealthCheck findFirstByDeletedFalseOrderByCheckedAtDesc();
    List<SystemHealthCheck> findByCheckedAtAfterAndDeletedFalseOrderByCheckedAtAsc(java.time.LocalDateTime after);
}
