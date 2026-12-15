package com.edupack.security.management.services;

import com.edupack.security.management.models.PasswordHistory;
import com.edupack.security.management.models.SecurityPolicy;
import com.edupack.security.management.repositories.PasswordHistoryRepository;
import com.edupack.usermanager.user.model.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PasswordPolicyService {

    private final SecurityPolicyService policyService;
    private final PasswordHistoryRepository historyRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordPolicyService(SecurityPolicyService policyService,
                                 PasswordHistoryRepository historyRepository,
                                 PasswordEncoder passwordEncoder) {
        this.policyService = policyService;
        this.historyRepository = historyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void validateNewPassword(User user, String password) {
        SecurityPolicy policy = policyService.getPolicy();
        List<String> violations = new ArrayList<>();
        String value = password == null ? "" : password;

        if (value.length() < policy.getPasswordMinLength()) {
            violations.add("at least " + policy.getPasswordMinLength() + " characters");
        }
        if (policy.isPasswordRequireUppercase() && !value.matches(".*[A-Z].*")) {
            violations.add("an uppercase letter");
        }
        if (policy.isPasswordRequireLowercase() && !value.matches(".*[a-z].*")) {
            violations.add("a lowercase letter");
        }
        if (policy.isPasswordRequireNumber() && !value.matches(".*\\d.*")) {
            violations.add("a number");
        }
        if (policy.isPasswordRequireSpecial() && !value.matches(".*[^A-Za-z0-9].*")) {
            violations.add("a special character");
        }
        if (passwordEncoder.matches(value, user.getPassword())) {
            violations.add("a value different from the current password");
        }
        if (policy.getPasswordHistoryCount() > 0) {
            List<PasswordHistory> history = historyRepository.findByUser_IdOrderByCreatedDateDesc(
                    user.getId(), PageRequest.of(0, policy.getPasswordHistoryCount()));
            if (history.stream().anyMatch(item -> passwordEncoder.matches(value, item.getPasswordHash()))) {
                violations.add("a password not used recently");
            }
        }

        if (!violations.isEmpty()) {
            throw new IllegalArgumentException("Password must contain " + String.join(", ", violations) + ".");
        }
    }

    @Transactional
    public void recordPassword(User user, String encodedPassword) {
        PasswordHistory history = new PasswordHistory();
        history.setUser(user);
        history.setPasswordHash(encodedPassword);
        historyRepository.save(history);

        SecurityPolicy policy = policyService.getPolicy();
        if (policy.getPasswordHistoryCount() > 0) {
            List<PasswordHistory> entries = historyRepository.findByUser_IdOrderByCreatedDateDesc(
                    user.getId(), PageRequest.of(0, 1000));
            if (entries.size() > policy.getPasswordHistoryCount()) {
                historyRepository.deleteAll(entries.subList(policy.getPasswordHistoryCount(), entries.size()));
            }
        }
    }
}
