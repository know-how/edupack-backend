package com.edupack.security.management.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.security.management.models.SystemDowntime;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SystemDowntimeRepository extends BaseDao<SystemDowntime> {
    List<SystemDowntime> findByDeletedFalseOrderByStartedAtDesc();
    Optional<SystemDowntime> findFirstByResolvedFalseAndDeletedFalseOrderByStartedAtDesc();
    List<SystemDowntime> findByStartedAtAfterAndDeletedFalseOrderByStartedAtDesc(LocalDateTime after);
}
