package com.edupack.security.management.services;

import com.edupack.security.jwt.JwtTokenUtil;
import com.edupack.security.management.models.SecurityPolicy;
import com.edupack.security.management.models.SecuritySession;
import com.edupack.security.management.repositories.SecuritySessionRepository;
import com.edupack.usermanager.user.model.User;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class SecuritySessionService {

    private final SecuritySessionRepository repository;
    private final SecurityPolicyService policyService;
    private final JwtTokenUtil jwtTokenUtil;

    public SecuritySessionService(SecuritySessionRepository repository,
                                  SecurityPolicyService policyService,
                                  JwtTokenUtil jwtTokenUtil) {
        this.repository = repository;
        this.policyService = policyService;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @Transactional
    public void recordLogin(User user, String accessToken, String ip, String userAgent) {
        SecurityPolicy policy = policyService.getPolicy();
        LocalDateTime now = LocalDateTime.now();
        List<SecuritySession> active = repository
                .findByUser_IdAndRevokedFalseAndExpiresAtAfterOrderByLastSeenAtDesc(user.getId(), now);

        while (active.size() >= Math.max(1, policy.getMaxSessionsPerUser())) {
            SecuritySession oldest = active.remove(active.size() - 1);
            oldest.setRevoked(true);
            oldest.setRevokedAt(now);
            oldest.setRevokedReason("Maximum concurrent sessions reached");
            repository.save(oldest);
        }

        SecuritySession session = new SecuritySession();
        session.setUser(user);
        session.setSessionId(jwtTokenUtil.extractJti(accessToken));
        session.setIpAddress(ip);
        session.setUserAgent(userAgent);
        session.setLastSeenAt(now);
        session.setExpiresAt(jwtTokenUtil.extractExpirationDate(accessToken).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDateTime());
        repository.save(session);
    }

    /**
     * Called by the JWT filter. Sessions created before the registry existed
     * remain valid, but every newly recorded session is idle/revocation checked.
     */
    @Transactional
    public boolean isSessionUsable(String accessToken) {
        try {
            String sessionId = jwtTokenUtil.extractJti(accessToken);
            if (sessionId == null || sessionId.isBlank()) {
                return true;
            }
            SecuritySession session = repository.findBySessionId(sessionId).orElse(null);
            if (session == null) {
                return true;
            }
            LocalDateTime now = LocalDateTime.now();
            if (session.isRevoked() || session.getExpiresAt() == null || session.getExpiresAt().isBefore(now)) {
                return false;
            }
            SecurityPolicy policy = policyService.getPolicy();
            LocalDateTime lastSeen = session.getLastSeenAt() == null
                    ? (session.getCreatedDate() == null ? now
                        : session.getCreatedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime())
                    : session.getLastSeenAt();
            if (policy.getIdleTimeoutMinutes() > 0
                    && lastSeen.plusMinutes(policy.getIdleTimeoutMinutes()).isBefore(now)) {
                session.setRevoked(true);
                session.setRevokedAt(now);
                session.setRevokedReason("Idle timeout");
                repository.save(session);
                return false;
            }
            if (lastSeen.plusSeconds(30).isBefore(now)) {
                repository.touchLastSeen(session.getId(), now, now.minusSeconds(30));
            }
            return true;
        } catch (RuntimeException ex) {
            return true;
        }
    }

    @Transactional
    public void revoke(Long id, String reason) {
        SecuritySession session = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Session not found."));
        session.setRevoked(true);
        session.setRevokedAt(LocalDateTime.now());
        session.setRevokedReason(reason);
        repository.save(session);
    }

    @Transactional
    public int revokeAllForUser(Long userId) {
        List<SecuritySession> sessions = repository
                .findByUser_IdAndRevokedFalseAndExpiresAtAfterOrderByLastSeenAtDesc(userId, LocalDateTime.now());
        sessions.forEach(session -> {
            session.setRevoked(true);
            session.setRevokedAt(LocalDateTime.now());
            session.setRevokedReason("Revoked by administrator");
        });
        repository.saveAll(sessions);
        return sessions.size();
    }

    @Transactional(readOnly = true)
    public List<SessionView> activeSessions() {
        return repository.findByRevokedFalseAndExpiresAtAfterOrderByLastSeenAtDesc(LocalDateTime.now())
                .stream()
                .map(SessionView::from)
                .toList();
    }

    public long activeSessionCount() {
        return repository.countByRevokedFalseAndExpiresAtAfter(LocalDateTime.now());
    }

    public record SessionView(Long id, Long userId, String username, String displayName,
                              String ipAddress, String userAgent, LocalDateTime createdAt,
                              LocalDateTime lastSeenAt, LocalDateTime expiresAt) {
        public static SessionView from(SecuritySession session) {
            String username = session.getUser() == null ? null : session.getUser().getUsername();
            String displayName = username;
            return new SessionView(session.getId(),
                    session.getUser() == null ? null : session.getUser().getId(),
                    username, displayName, session.getIpAddress(), session.getUserAgent(),
                    session.getCreatedDate() == null ? null
                            : session.getCreatedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime(),
                    session.getLastSeenAt(), session.getExpiresAt());
        }
    }
}
