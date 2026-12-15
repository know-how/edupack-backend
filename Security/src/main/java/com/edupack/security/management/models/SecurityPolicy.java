package com.edupack.security.management.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "security_policy")
public class SecurityPolicy extends BaseEntity {

    private int sessionTimeoutMinutes = 30;
    private int idleTimeoutMinutes = 15;
    private int maxSessionsPerUser = 5;
    private int maxFailedLoginAttempts = 5;
    private int lockoutMinutes = 15;

    private int passwordMinLength = 8;
    private boolean passwordRequireUppercase = true;
    private boolean passwordRequireLowercase = true;
    private boolean passwordRequireNumber = true;
    private boolean passwordRequireSpecial = true;
    private int passwordExpiryDays = 90;
    private int passwordHistoryCount = 5;

    private boolean forceTwoFactor = false;
    private boolean rememberMeEnabled = true;
    private int auditRetentionDays = 365;
}
