package com.edupack.security.management.services;

import com.edupack.security.management.models.SecurityPolicy;
import com.edupack.security.management.models.UserSecurityProfile;
import com.edupack.security.management.repositories.UserSecurityProfileRepository;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserSecurityProfileService {

    private final UserSecurityProfileRepository repository;
    private final UserRepository userRepository;

    public UserSecurityProfileService(UserSecurityProfileRepository repository,
                                      UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Transactional
    public UserSecurityProfile getOrCreate(User user) {
        return repository.findByUser_Id(user.getId()).orElseGet(() -> {
            UserSecurityProfile profile = new UserSecurityProfile();
            profile.setUser(user);
            profile.setActive(true);
            profile.setPasswordChangedAt(LocalDateTime.now());
            return repository.save(profile);
        });
    }

    @Transactional
    public UserSecurityProfile getOrCreate(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        return getOrCreate(user);
    }

    @Transactional
    public UserSecurityProfile markFailedLogin(String username, SecurityPolicy policy) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            return null;
        }
        UserSecurityProfile profile = getOrCreate(user);
        int attempts = profile.getFailedLoginAttempts() + 1;
        profile.setFailedLoginAttempts(attempts);
        if (attempts >= policy.getMaxFailedLoginAttempts()) {
            profile.setLockedUntil(LocalDateTime.now().plusMinutes(policy.getLockoutMinutes()));
        }
        return repository.save(profile);
    }

    @Transactional
    public UserSecurityProfile markLoginSuccess(User user, String ip, String userAgent) {
        UserSecurityProfile profile = getOrCreate(user);
        profile.setFailedLoginAttempts(0);
        profile.setLockedUntil(null);
        profile.setLastLoginAt(LocalDateTime.now());
        profile.setLastLoginIp(ip);
        profile.setLastLoginUserAgent(userAgent);
        return repository.save(profile);
    }

    @Transactional
    public UserSecurityProfile unlock(Long userId) {
        UserSecurityProfile profile = repository.findByUser_Id(userId)
                .orElseThrow(() -> new IllegalArgumentException("Security profile not found."));
        profile.setFailedLoginAttempts(0);
        profile.setLockedUntil(null);
        return repository.save(profile);
    }

    @Transactional
    public UserSecurityProfile beginTwoFactorSetup(String username, String secret) {
        UserSecurityProfile profile = getOrCreate(username);
        profile.setTwoFactorSecret(secret);
        profile.setTwoFactorEnabled(false);
        profile.setTwoFactorConfirmedAt(null);
        return repository.save(profile);
    }

    @Transactional
    public UserSecurityProfile confirmTwoFactor(String username) {
        UserSecurityProfile profile = getOrCreate(username);
        profile.setTwoFactorEnabled(true);
        profile.setTwoFactorConfirmedAt(LocalDateTime.now());
        return repository.save(profile);
    }

    @Transactional
    public UserSecurityProfile disableTwoFactor(String username) {
        UserSecurityProfile profile = getOrCreate(username);
        profile.setTwoFactorEnabled(false);
        profile.setTwoFactorSecret(null);
        profile.setTwoFactorConfirmedAt(null);
        return repository.save(profile);
    }

    @Transactional
    public UserSecurityProfile recordPasswordChange(User user) {
        UserSecurityProfile profile = getOrCreate(user);
        profile.setPasswordChangedAt(LocalDateTime.now());
        profile.setMustChangePassword(false);
        return repository.save(profile);
    }

    @Transactional(readOnly = true)
    public List<UserSecurityProfile> findAll() {
        return repository.findByDeletedFalseOrderByUser_UsernameAsc();
    }

    @Transactional(readOnly = true)
    public List<SecurityUserView> userViews() {
        return repository.findByDeletedFalseOrderByUser_UsernameAsc().stream()
                .map(profile -> new SecurityUserView(
                        profile.getUser().getId(),
                        profile.getUser().getUsername(),
                        profile.getUser().getEmail(),
                        profile.getUser().isEnabled(),
                        profile.isTwoFactorEnabled(),
                        profile.getFailedLoginAttempts(),
                        profile.getLockedUntil(),
                        profile.getLastLoginAt(),
                        profile.isMustChangePassword(),
                        profile.getPasswordChangedAt()))
                .toList();
    }

    public record SecurityUserView(Long userId, String username, String email, boolean enabled,
                                   boolean twoFactorEnabled, int failedLoginAttempts,
                                   LocalDateTime lockedUntil, LocalDateTime lastLoginAt,
                                   boolean mustChangePassword, LocalDateTime passwordChangedAt) {
    }

    public boolean isPasswordExpired(UserSecurityProfile profile, int expiryDays) {
        if (expiryDays <= 0 || profile.getPasswordChangedAt() == null) {
            return false;
        }
        return profile.getPasswordChangedAt().plusDays(expiryDays).isBefore(LocalDateTime.now());
    }
}
