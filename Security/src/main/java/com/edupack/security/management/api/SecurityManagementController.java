package com.edupack.security.management.api;

import com.edupack.security.management.models.SecurityAuditLog;
import com.edupack.security.management.models.SecurityPolicy;
import com.edupack.security.management.models.UserSecurityProfile;
import com.edupack.security.management.services.PasswordPolicyService;
import com.edupack.security.management.services.SecurityAuditService;
import com.edupack.security.management.services.SecurityPolicyService;
import com.edupack.security.management.services.SecuritySessionService;
import com.edupack.security.management.services.TwoFactorService;
import com.edupack.security.management.services.UserSecurityProfileService;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Security Management")
@RequestMapping("/v1/security")
public class SecurityManagementController {

    private final SecurityPolicyService policyService;
    private final SecuritySessionService sessionService;
    private final SecurityAuditService auditService;
    private final UserSecurityProfileService profileService;
    private final TwoFactorService twoFactorService;
    private final PasswordPolicyService passwordPolicyService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SecurityManagementController(SecurityPolicyService policyService,
                                        SecuritySessionService sessionService,
                                        SecurityAuditService auditService,
                                        UserSecurityProfileService profileService,
                                        TwoFactorService twoFactorService,
                                        PasswordPolicyService passwordPolicyService,
                                        UserRepository userRepository,
                                        PasswordEncoder passwordEncoder) {
        this.policyService = policyService;
        this.sessionService = sessionService;
        this.auditService = auditService;
        this.profileService = profileService;
        this.twoFactorService = twoFactorService;
        this.passwordPolicyService = passwordPolicyService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/policy")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Get security policy")
    public SecurityPolicy getPolicy() {
        return policyService.getPolicy();
    }

    @PutMapping("/policy")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Update security policy")
    public SecurityPolicy updatePolicy(@RequestBody SecurityPolicy policy, Principal principal) {
        SecurityPolicy updated = policyService.update(policy);
        auditService.log("SECURITY_POLICY_UPDATED", "WARN", currentUser(principal),
                principal == null ? null : principal.getName(), null, null,
                "Security policy updated");
        return updated;
    }

    @GetMapping("/overview")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Security dashboard metrics")
    public Map<String, Object> overview() {
        LocalDateTime since = LocalDateTime.now().minusHours(24);
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("activeSessions", sessionService.activeSessionCount());
        metrics.put("users", userRepository.count());
        metrics.put("twoFactorUsers", profileService.userViews().stream()
                .filter(UserSecurityProfileService.SecurityUserView::twoFactorEnabled).count());
        metrics.put("lockedUsers", profileService.userViews().stream()
                .filter(view -> view.lockedUntil() != null && view.lockedUntil().isAfter(LocalDateTime.now())).count());
        metrics.put("auditEvents24h", auditService.eventsSince(since));
        metrics.put("warnings24h", auditService.warningsSince(since));
        return metrics;
    }

    @GetMapping("/sessions")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "List active login sessions")
    public List<SecuritySessionService.SessionView> sessions() {
        return sessionService.activeSessions();
    }

    @DeleteMapping("/sessions/{sessionId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Revoke a login session")
    public Map<String, String> revokeSession(@PathVariable Long sessionId, Principal principal) {
        sessionService.revoke(sessionId, "Revoked by administrator");
        auditService.log("SESSION_REVOKED", "WARN", currentUser(principal),
                principal == null ? null : principal.getName(), null, null,
                "Session " + sessionId + " revoked");
        return Map.of("message", "Session revoked");
    }

    @DeleteMapping("/users/{userId}/sessions")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Revoke every session for a user")
    public Map<String, Object> revokeUserSessions(@PathVariable Long userId, Principal principal) {
        int revoked = sessionService.revokeAllForUser(userId);
        auditService.log("USER_SESSIONS_REVOKED", "WARN", currentUser(principal),
                principal == null ? null : principal.getName(), null, null,
                "Revoked " + revoked + " session(s) for user " + userId);
        return Map.of("message", "Sessions revoked", "revoked", revoked);
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Recent security audit events")
    public List<SecurityAuditLog> auditLogs(@RequestParam(defaultValue = "200") int limit) {
        return auditService.recent(limit);
    }

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Per-user security status")
    public List<UserSecurityProfileService.SecurityUserView> users() {
        return profileService.userViews();
    }

    @PostMapping("/users/{userId}/unlock")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Unlock a locked user account")
    public Map<String, String> unlock(@PathVariable Long userId, Principal principal) {
        profileService.unlock(userId);
        auditService.log("USER_UNLOCKED", "WARN", currentUser(principal),
                principal == null ? null : principal.getName(), null, null,
                "User " + userId + " unlocked");
        return Map.of("message", "User unlocked");
    }

    @PostMapping("/users/{userId}/reset-two-factor")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Operation(summary = "Reset a user's two-factor authentication")
    @Transactional
    public Map<String, String> resetTwoFactor(@PathVariable Long userId, Principal principal) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        profileService.disableTwoFactor(user.getUsername());
        auditService.log("USER_2FA_RESET", "WARN", currentUser(principal),
                principal == null ? null : principal.getName(), null, null,
                "Two-factor reset for user " + userId);
        return Map.of("message", "Two-factor authentication reset");
    }

    @GetMapping("/two-factor/status")
    @Operation(summary = "Current user's two-factor status")
    public Map<String, Object> twoFactorStatus(Principal principal) {
        UserSecurityProfile profile = profileService.getOrCreate(requireUsername(principal));
        return Map.of(
                "enabled", profile.isTwoFactorEnabled(),
                "confirmedAt", profile.getTwoFactorConfirmedAt() == null
                        ? "" : profile.getTwoFactorConfirmedAt().toString());
    }

    @PostMapping("/two-factor/setup")
    @Operation(summary = "Start two-factor setup")
    public TwoFactorService.SetupResponse setupTwoFactor(Principal principal) {
        return twoFactorService.beginSetup(requireUsername(principal));
    }

    @PostMapping("/two-factor/confirm")
    @Operation(summary = "Confirm two-factor setup")
    public Map<String, String> confirmTwoFactor(@RequestBody CodeRequest request, Principal principal) {
        String username = requireUsername(principal);
        twoFactorService.confirmSetup(username, request.code());
        auditService.log("2FA_ENABLED", "INFO", currentUser(principal), username, null, null,
                "Two-factor authentication enabled");
        return Map.of("message", "Two-factor authentication enabled");
    }

    @PostMapping("/two-factor/disable")
    @Operation(summary = "Disable two-factor authentication")
    public Map<String, String> disableTwoFactor(@RequestBody CodeRequest request, Principal principal) {
        String username = requireUsername(principal);
        twoFactorService.disable(username, request.code());
        auditService.log("2FA_DISABLED", "WARN", currentUser(principal), username, null, null,
                "Two-factor authentication disabled");
        return Map.of("message", "Two-factor authentication disabled");
    }

    @PostMapping("/change-password")
    @Operation(summary = "Change the signed-in user's password under the active policy")
    @Transactional
    public Map<String, String> changePassword(@RequestBody ChangePasswordRequest request, Principal principal) {
        User user = userRepository.findByUsername(requireUsername(principal))
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        passwordPolicyService.validateNewPassword(user, request.newPassword());
        String encoded = passwordEncoder.encode(request.newPassword());
        user.setPassword(encoded);
        userRepository.save(user);
        passwordPolicyService.recordPassword(user, encoded);
        profileService.recordPasswordChange(user);
        auditService.log("PASSWORD_CHANGED", "INFO", user, user.getUsername(), null, null,
                "Password changed by user");
        return Map.of("message", "Password changed");
    }

    private User currentUser(Principal principal) {
        if (principal == null) {
            return null;
        }
        return userRepository.findByUsername(principal.getName()).orElse(null);
    }

    private String requireUsername(Principal principal) {
        if (principal == null) {
            throw new IllegalArgumentException("Authentication is required.");
        }
        return principal.getName();
    }

    public record CodeRequest(String code) {
    }

    public record ChangePasswordRequest(String currentPassword, String newPassword) {
    }
}
