package com.edupack.security.management.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "password_change_request")
public class PasswordChangeRequest extends BaseEntity {

    private Long userId;
    @Column(nullable = false, length = 128)
    private String username;
    private String email;
    @Column(length = 1000)
    private String reason;
    @Column(nullable = false, length = 40)
    private String status = "PENDING_CONFIRMATION";
    @Column(name = "requires_two_factor")
    private boolean requiresTwoFactor;
    private LocalDateTime confirmedAt;
    private LocalDateTime approvedAt;
    private String approvedBy;
    private LocalDateTime rejectedAt;
    @Column(length = 1000)
    private String rejectionReason;
    @Column(length = 32)
    private String otpCode;
    private LocalDateTime otpExpiresAt;
    private LocalDateTime otpUsedAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    @Column(name = "password_changed")
    private boolean passwordChanged;
}
