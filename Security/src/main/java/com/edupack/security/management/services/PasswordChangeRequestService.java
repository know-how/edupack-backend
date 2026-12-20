package com.edupack.security.management.services;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.security.management.models.PasswordChangeRequest;
import com.edupack.security.management.repositories.PasswordChangeRequestRepository;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PasswordChangeRequestService {

    private static final List<String> ACTIVE_STATUSES = List.of("PENDING_CONFIRMATION", "PENDING_IT", "OTP_ISSUED");
    private static final String OTP_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final PasswordChangeRequestRepository repository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicyService passwordPolicyService;
    private final UserSecurityProfileService profileService;
    private final SecuritySessionService sessionService;
    private final TwoFactorService twoFactorService;
    private final SecurityAuditService auditService;

    @Transactional
    public PasswordChangeRequest request(String username, String reason, String ip, String userAgent) {
        User user = requireUser(username);
        PasswordChangeRequest existing = repository
                .findFirstByUserIdAndStatusInAndDeletedFalseOrderByCreatedDateDesc(user.getId(), ACTIVE_STATUSES)
                .orElse(null);
        if (existing != null) {
            auditService.log("PASSWORD_CHANGE_REQUEST_EXISTS", "INFO", user, user.getUsername(), ip, userAgent,
                    "Existing password change request is already " + existing.getStatus(), context("Security", "Review request", "PASSWORD_CHANGE"));
            return existing;
        }
        PasswordChangeRequest request = new PasswordChangeRequest();
        request.setUserId(user.getId());
        request.setUsername(user.getUsername());
        request.setEmail(user.getEmail());
        request.setReason(reason == null ? null : reason.trim());
        request.setStatus("PENDING_CONFIRMATION");
        request.setRequiresTwoFactor(twoFactorService.isTwoFactorEnabled(user.getUsername()));
        request.setDeleted(false);
        request.setActive(true);
        request = repository.save(request);
        auditService.log("PASSWORD_CHANGE_REQUESTED", "INFO", user, user.getUsername(), ip, userAgent,
                "User requested a password change. Current password remains unchanged until IT approval and OTP completion.",
                context("Security", "Request password change", "PASSWORD_CHANGE"));
        return request;
    }

    @Transactional(readOnly = true)
    public List<PasswordChangeRequest> listAll() {
        return repository.findByDeletedFalseOrderByCreatedDateDesc();
    }

    @Transactional(readOnly = true)
    public List<PasswordChangeRequest> listForUser(Long userId) {
        return repository.findByUserIdAndDeletedFalseOrderByCreatedDateDesc(userId);
    }

    @Transactional
    public PasswordChangeRequest confirm(Long id, String username, String ip, String userAgent) {
        PasswordChangeRequest request = requireOwned(id, username);
        if (!"PENDING_CONFIRMATION".equals(request.getStatus())) {
            throw new InvalidRequestException("Only requests awaiting user confirmation can be confirmed");
        }
        request.setStatus("PENDING_IT");
        request.setConfirmedAt(LocalDateTime.now());
        request = repository.save(request);
        User user = userRepository.findById(request.getUserId()).orElse(null);
        auditService.log("PASSWORD_CHANGE_CONFIRMED", "INFO", user, request.getUsername(), ip, userAgent,
                "User confirmed that they requested a password change; awaiting IT approval.",
                context("Security", "Confirm password change request", "PASSWORD_CHANGE"));
        return request;
    }

    @Transactional
    public PasswordChangeRequest cancel(Long id, String username, String ip, String userAgent) {
        PasswordChangeRequest request = requireOwned(id, username);
        if ("COMPLETED".equals(request.getStatus())) {
            throw new InvalidRequestException("Completed requests cannot be cancelled");
        }
        request.setStatus("CANCELLED");
        request.setCancelledAt(LocalDateTime.now());
        request = repository.save(request);
        User user = userRepository.findById(request.getUserId()).orElse(null);
        auditService.log("PASSWORD_CHANGE_CANCELLED", "WARN", user, request.getUsername(), ip, userAgent,
                "Password change request cancelled; current password remains active.",
                context("Security", "Cancel password change request", "PASSWORD_CHANGE"));
        return request;
    }

    @Transactional
    public PasswordChangeRequest approve(Long id, String approvedBy, String ip, String userAgent) {
        PasswordChangeRequest request = repository.findById(id)
                .filter(r -> !r.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Password change request not found: " + id));
        if (!"PENDING_IT".equals(request.getStatus())) {
            throw new InvalidRequestException("IT can only approve requests confirmed by the user (current status: " + request.getStatus() + ")");
        }
        String otp = generateOtp();
        request.setOtpCode(otp);
        request.setOtpExpiresAt(LocalDateTime.now().plusMinutes(15));
        request.setStatus("OTP_ISSUED");
        request.setApprovedAt(LocalDateTime.now());
        request.setApprovedBy(approvedBy);
        request = repository.save(request);
        User user = userRepository.findById(request.getUserId()).orElse(null);
        auditService.log("PASSWORD_CHANGE_APPROVED_OTP_GENERATED", "WARN", user, request.getUsername(), ip, userAgent,
                "IT approved password change for user " + request.getUsername() + " and generated a one-time password"
                        + (request.isRequiresTwoFactor() ? " (two-factor authentication enabled)." : "."),
                context("Security", "Approve password change request", "PASSWORD_CHANGE", "OTP issued"));
        return request;
    }

    @Transactional
    public PasswordChangeRequest reject(Long id, String reason, String rejectedBy, String ip, String userAgent) {
        PasswordChangeRequest request = repository.findById(id)
                .filter(r -> !r.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Password change request not found: " + id));
        if ("COMPLETED".equals(request.getStatus())) {
            throw new InvalidRequestException("Completed requests cannot be rejected");
        }
        if ("OTP_ISSUED".equals(request.getStatus())) {
            throw new InvalidRequestException("OTP has already been issued; complete or cancel the request instead");
        }
        request.setStatus("REJECTED");
        request.setRejectedAt(LocalDateTime.now());
        request.setRejectionReason(reason == null ? "Rejected by IT after verification" : reason.trim());
        request = repository.save(request);
        User user = userRepository.findById(request.getUserId()).orElse(null);
        auditService.log("PASSWORD_CHANGE_REJECTED", "WARN", user, request.getUsername(), ip, userAgent,
                "IT rejected password change request: " + request.getRejectionReason() + ". Current password remains unchanged.",
                context("Security", "Reject password change request", "PASSWORD_CHANGE"));
        return request;
    }

    @Transactional
    public Map<String, Object> complete(String username, String otp, String newPassword,
                                        String twoFactorCode, String ip, String userAgent) {
        if (username == null || username.isBlank()) throw new InvalidRequestException("Username is required");
        if (otp == null || otp.isBlank()) throw new InvalidRequestException("One-time password is required");
        User user = userRepository.findByUsername(username.trim())
                .or(() -> userRepository.findByEmail(username.trim()))
                .orElseThrow(() -> new InvalidRequestException("User not found"));
        PasswordChangeRequest request = repository
                .findFirstByUsernameIgnoreCaseAndStatusAndDeletedFalseOrderByCreatedDateDesc(user.getUsername(), "OTP_ISSUED")
                .orElseThrow(() -> new InvalidRequestException("No approved password change request with an active OTP was found for this user"));
        if (request.getOtpExpiresAt() == null || request.getOtpExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidRequestException("The one-time password has expired. Ask IT to generate a new one.");
        }
        if (request.getOtpCode() == null || !request.getOtpCode().equalsIgnoreCase(otp.trim())) {
            auditService.log("PASSWORD_CHANGE_OTP_FAILED", "WARN", user, user.getUsername(), ip, userAgent,
                    "Invalid one-time password supplied for password change request " + request.getId(),
                    context("Security", "Redeem password change OTP", "PASSWORD_CHANGE", "Invalid OTP"));
            throw new InvalidRequestException("Invalid one-time password");
        }
        if (request.isRequiresTwoFactor() && twoFactorCode != null && !twoFactorCode.isBlank()) {
            if (!twoFactorService.verifyForUser(user.getUsername(), twoFactorCode.trim())) {
                throw new InvalidRequestException("Invalid two-factor authentication code");
            }
        }
        passwordPolicyService.validateNewPassword(user, newPassword);
        String encoded = passwordEncoder.encode(newPassword);
        user.setPassword(encoded);
        userRepository.save(user);
        passwordPolicyService.recordPassword(user, encoded);
        profileService.recordPasswordChange(user);
        sessionService.revokeAllForUser(user.getId());
        request.setOtpUsedAt(LocalDateTime.now());
        request.setCompletedAt(LocalDateTime.now());
        request.setStatus("COMPLETED");
        request.setPasswordChanged(true);
        repository.save(request);
        auditService.log("PASSWORD_CHANGE_COMPLETED", "WARN", user, user.getUsername(), ip, userAgent,
                "Password changed through IT-approved OTP workflow. All previous sessions were revoked.",
                context("Security", "Complete password change", "PASSWORD_CHANGE", "Completed"));
        return Map.of("message", "Password changed successfully. Please sign in with your new password.",
                "username", user.getUsername());
    }

    private PasswordChangeRequest requireOwned(Long id, String username) {
        PasswordChangeRequest request = repository.findById(id)
                .filter(r -> !r.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Password change request not found: " + id));
        User user = requireUser(username);
        if (request.getUserId() != null && !request.getUserId().equals(user.getId())
                && !request.getUsername().equalsIgnoreCase(user.getUsername())) {
            throw new InvalidRequestException("You can only manage your own password change requests");
        }
        return request;
    }

    private User requireUser(String username) {
        if (username == null || username.isBlank()) throw new InvalidRequestException("Authentication is required");
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidRequestException("User not found"));
    }

    private String generateOtp() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) sb.append(OTP_CHARS.charAt(RANDOM.nextInt(OTP_CHARS.length())));
        return sb.toString();
    }

    private SecurityAuditService.AuditContext context(String module, String action, String resourceId) {
        return context(module, action, resourceId, null);
    }

    private SecurityAuditService.AuditContext context(String module, String action, String resourceId, String outcome) {
        return new SecurityAuditService.AuditContext(module, action, null, null, null, null, outcome, resourceId);
    }
}
