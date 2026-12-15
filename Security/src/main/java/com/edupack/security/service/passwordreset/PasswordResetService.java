package com.edupack.security.service.passwordreset;

import com.edupack.security.management.services.PasswordPolicyService;
import com.edupack.security.management.services.UserSecurityProfileService;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Password reset flow:
 * <ol>
 *   <li>request: an email is submitted — a random token is generated, only
 *       its SHA-256 hash is persisted (30-minute expiry), and the link is
 *       delivered via {@link PasswordResetNotifier}. The response is the
 *       same whether or not the account exists (no user enumeration).</li>
 *   <li>confirm: token + new password — the hash is looked up, expiry and
 *       single-use are enforced, the password is re-encoded, and the token
 *       is marked used.</li>
 * </ol>
 */
@Slf4j
@Service
public class PasswordResetService {

    private static final long TOKEN_TTL_MINUTES = 30;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final JdbcTemplate jdbcTemplate;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetNotifier notifier;
    private final boolean exposeTokenInResponse;
    private final PasswordPolicyService passwordPolicyService;
    private final UserSecurityProfileService profileService;

    public PasswordResetService(
            JdbcTemplate jdbcTemplate,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            PasswordResetNotifier notifier,
            @Value("${edupack.security.expose-reset-token:false}") boolean exposeTokenInResponse,
            PasswordPolicyService passwordPolicyService,
            UserSecurityProfileService profileService) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.notifier = notifier;
        this.exposeTokenInResponse = exposeTokenInResponse;
        this.passwordPolicyService = passwordPolicyService;
        this.profileService = profileService;
    }

    /**
     * Initiates a reset. Always returns a generic success message so callers
     * cannot learn whether an account exists for the submitted email.
     */
    @Transactional
    public PasswordResetResponse requestReset(PasswordResetRequest request) {
        String email = normalizeEmail(request.getEmail());
        Optional<User> userOptional = userRepository.findByEmail(email);

        String issuedToken = null;
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            String token = generateToken();
            String tokenHash = sha256(token);

            // Invalidate any previous reset tokens for this user.
            jdbcTemplate.update("DELETE FROM password_reset_token WHERE user_id = ?", user.getId());
            jdbcTemplate.update(
                    "INSERT INTO password_reset_token (token_hash, user_id, expires_at) VALUES (?, ?, ?)",
                    tokenHash,
                    user.getId(),
                    Timestamp.from(Instant.now().plus(TOKEN_TTL_MINUTES, ChronoUnit.MINUTES)));

            notifier.sendResetLink(user.getEmail(), user.getUsername(), token);
            if (exposeTokenInResponse) {
                issuedToken = token;
                log.info("Dev mode: returning plaintext reset token in API response (disable "
                        + "edupack.security.expose-reset-token in production).");
            }
            log.info("Password reset token issued for user id={}", user.getId());
        } else {
            log.info("Password reset requested for unknown email '{}' — no token issued (anti-enumeration)", email);
        }

        return PasswordResetResponse.builder()
                .message("If an account exists for that email, a password reset link has been sent.")
                .resetToken(issuedToken)
                .build();
    }

    @Transactional
    public PasswordResetResponse confirmReset(PasswordResetConfirmRequest request) {
        String token = request.getToken() == null ? "" : request.getToken().trim();
        String newPassword = request.getNewPassword();
        if (token.isEmpty()) {
            throw new IllegalArgumentException("Reset token is required.");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters long.");
        }

        String tokenHash = sha256(token);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, user_id, expires_at, used_at FROM password_reset_token WHERE token_hash = ?",
                tokenHash);

        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Invalid or expired reset token.");
        }

        Map<String, Object> row = rows.get(0);
        long tokenId = ((Number) row.get("id")).longValue();
        long userId = ((Number) row.get("user_id")).longValue();
        Instant expiresAt = ((Timestamp) row.get("expires_at")).toInstant();
        Timestamp usedAt = (Timestamp) row.get("used_at");

        if (usedAt != null) {
            throw new IllegalArgumentException("This reset token has already been used.");
        }
        if (expiresAt.isBefore(Instant.now())) {
            throw new IllegalArgumentException("This reset token has expired. Please request a new one.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Account no longer exists."));

        passwordPolicyService.validateNewPassword(user, newPassword);
        String encoded = passwordEncoder.encode(newPassword);
        user.setPassword(encoded);
        userRepository.save(user);
        passwordPolicyService.recordPassword(user, encoded);
        profileService.recordPasswordChange(user);

        jdbcTemplate.update(
                "UPDATE password_reset_token SET used_at = ? WHERE id = ?",
                Timestamp.from(Instant.now()), tokenId);

        log.info("Password reset completed for user id={}", userId);
        return PasswordResetResponse.builder()
                .message("Your password has been reset. You can now sign in.")
                .build();
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

}
