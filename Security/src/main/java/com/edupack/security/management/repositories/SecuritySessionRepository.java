package com.edupack.security.management.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.security.management.models.SecuritySession;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SecuritySessionRepository extends BaseDao<SecuritySession> {

    Optional<SecuritySession> findBySessionId(String sessionId);

    List<SecuritySession> findByRevokedFalseAndExpiresAtAfterOrderByLastSeenAtDesc(LocalDateTime now);

    List<SecuritySession> findByUser_IdAndRevokedFalseAndExpiresAtAfterOrderByLastSeenAtDesc(
            Long userId, LocalDateTime now);

    List<SecuritySession> findByUser_UsernameAndRevokedFalseAndExpiresAtAfterOrderByLastSeenAtDesc(
            String username, LocalDateTime now);

    long countByRevokedFalseAndExpiresAtAfter(LocalDateTime now);

    /**
     * Concurrent requests from the same session must not fight over JPA's
     * optimistic version column. A direct conditional update is atomic in the
     * database and safely ignores a concurrent touch by another request.
     */
    @Modifying
    @Query("update SecuritySession s set s.lastSeenAt = :now "
            + "where s.id = :id and (s.lastSeenAt is null or s.lastSeenAt < :threshold)")
    int touchLastSeen(@Param("id") Long id,
                      @Param("now") LocalDateTime now,
                      @Param("threshold") LocalDateTime threshold);
}
