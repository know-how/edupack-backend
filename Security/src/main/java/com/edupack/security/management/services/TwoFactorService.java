package com.edupack.security.management.services;

import com.edupack.security.management.models.UserSecurityProfile;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TwoFactorService {

    private static final long CHALLENGE_TTL_SECONDS = 300;

    private final TotpService totpService;
    private final UserSecurityProfileService profileService;
    private final UserRepository userRepository;

    private final Map<String, Challenge> challenges = new ConcurrentHashMap<>();

    public TwoFactorService(TotpService totpService,
                            UserSecurityProfileService profileService,
                            UserRepository userRepository) {
        this.totpService = totpService;
        this.profileService = profileService;
        this.userRepository = userRepository;
    }

    public record SetupResponse(String secret, String otpauthUri) {
    }

    public record Challenge(String username, Instant expiresAt) {
    }

    @Transactional
    public SetupResponse beginSetup(String username) {
        UserSecurityProfile profile = profileService.getOrCreate(username);
        String secret = profile.getTwoFactorSecret();
        if (secret == null || secret.isBlank() || profile.isTwoFactorEnabled()) {
            secret = totpService.generateSecret();
            profileService.beginTwoFactorSetup(username, secret);
        }
        return new SetupResponse(secret, totpService.provisioningUri(username, secret, "Edupack ERP"));
    }

    @Transactional
    public void confirmSetup(String username, String code) {
        UserSecurityProfile profile = profileService.getOrCreate(username);
        if (!totpService.verify(profile.getTwoFactorSecret(), code)) {
            throw new IllegalArgumentException("The verification code is incorrect.");
        }
        profileService.confirmTwoFactor(username);
    }

    @Transactional
    public void disable(String username, String code) {
        UserSecurityProfile profile = profileService.getOrCreate(username);
        if (profile.isTwoFactorEnabled()
                && !totpService.verify(profile.getTwoFactorSecret(), code)) {
            throw new IllegalArgumentException("The verification code is incorrect.");
        }
        profileService.disableTwoFactor(username);
    }

    public boolean verifyForUser(String username, String code) {
        UserSecurityProfile profile = profileService.getOrCreate(username);
        return profile.isTwoFactorEnabled()
                && totpService.verify(profile.getTwoFactorSecret(), code);
    }

    public String createChallenge(String username) {
        cleanupExpired();
        String token = UUID.randomUUID().toString();
        challenges.put(token, new Challenge(username, Instant.now().plusSeconds(CHALLENGE_TTL_SECONDS)));
        return token;
    }

    public String consumeChallenge(String token) {
        if (token == null) {
            return null;
        }
        Challenge challenge = challenges.remove(token);
        if (challenge == null || challenge.expiresAt().isBefore(Instant.now())) {
            return null;
        }
        return challenge.username();
    }

    public boolean isTwoFactorEnabled(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        return profileService.getOrCreate(user).isTwoFactorEnabled();
    }

    private void cleanupExpired() {
        Instant now = Instant.now();
        challenges.entrySet().removeIf(entry -> entry.getValue().expiresAt().isBefore(now));
    }
}
