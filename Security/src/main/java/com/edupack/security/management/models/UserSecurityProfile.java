package com.edupack.security.management.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.user.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "user_security_profile", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_security_profile_user", columnNames = "user_id")
})
public class UserSecurityProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private boolean twoFactorEnabled = false;

    @JsonIgnore
    @Column(length = 128)
    private String twoFactorSecret;

    private LocalDateTime twoFactorConfirmedAt;

    private int failedLoginAttempts = 0;

    private LocalDateTime lockedUntil;

    private LocalDateTime passwordChangedAt;

    private boolean mustChangePassword = false;

    private LocalDateTime lastLoginAt;

    @Column(length = 64)
    private String lastLoginIp;

    @Column(length = 512)
    private String lastLoginUserAgent;
}
