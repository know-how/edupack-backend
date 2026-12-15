package com.edupack.security.management.services;

import com.edupack.security.management.models.SecurityPolicy;
import com.edupack.security.management.repositories.SecurityPolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SecurityPolicyService {

    private final SecurityPolicyRepository repository;

    public SecurityPolicyService(SecurityPolicyRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public SecurityPolicy getPolicy() {
        return repository.findById(1L).orElseGet(() -> {
            SecurityPolicy policy = new SecurityPolicy();
            policy.setActive(true);
            return repository.save(policy);
        });
    }

    @Transactional
    public SecurityPolicy update(SecurityPolicy input) {
        SecurityPolicy policy = getPolicy();
        policy.setSessionTimeoutMinutes(clamp(input.getSessionTimeoutMinutes(), 5, 1440, 30));
        policy.setIdleTimeoutMinutes(clamp(input.getIdleTimeoutMinutes(), 1, 240, 15));
        policy.setMaxSessionsPerUser(clamp(input.getMaxSessionsPerUser(), 1, 50, 5));
        policy.setMaxFailedLoginAttempts(clamp(input.getMaxFailedLoginAttempts(), 1, 20, 5));
        policy.setLockoutMinutes(clamp(input.getLockoutMinutes(), 1, 1440, 15));

        policy.setPasswordMinLength(clamp(input.getPasswordMinLength(), 6, 64, 8));
        policy.setPasswordRequireUppercase(input.isPasswordRequireUppercase());
        policy.setPasswordRequireLowercase(input.isPasswordRequireLowercase());
        policy.setPasswordRequireNumber(input.isPasswordRequireNumber());
        policy.setPasswordRequireSpecial(input.isPasswordRequireSpecial());
        policy.setPasswordExpiryDays(clamp(input.getPasswordExpiryDays(), 0, 3650, 90));
        policy.setPasswordHistoryCount(clamp(input.getPasswordHistoryCount(), 0, 24, 5));

        policy.setForceTwoFactor(input.isForceTwoFactor());
        policy.setRememberMeEnabled(input.isRememberMeEnabled());
        policy.setAuditRetentionDays(clamp(input.getAuditRetentionDays(), 7, 3650, 365));
        return repository.save(policy);
    }

    private int clamp(int value, int min, int max, int fallback) {
        if (value <= 0) {
            return fallback;
        }
        return Math.max(min, Math.min(max, value));
    }
}
