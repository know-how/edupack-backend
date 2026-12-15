package com.edupack.security.management.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.user.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "security_session", uniqueConstraints = {
        @UniqueConstraint(name = "uk_security_session_session_id", columnNames = "session_id")
})
public class SecuritySession extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "session_id", nullable = false, length = 128)
    private String sessionId;

    @Column(length = 64)
    private String ipAddress;

    @Column(length = 512)
    private String userAgent;

    private LocalDateTime lastSeenAt;

    private LocalDateTime expiresAt;

    private boolean revoked = false;

    private LocalDateTime revokedAt;

    @Column(length = 255)
    private String revokedReason;
}
