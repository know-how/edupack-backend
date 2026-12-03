package com.edupack.security.service.passwordreset;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Default notifier — logs the reset link so the flow works without an
 * SMTP server. Swap for a real email service in production.
 */
@Slf4j
@Service
public class LoggingPasswordResetNotifier implements PasswordResetNotifier {

    private final String resetBaseUrl;

    public LoggingPasswordResetNotifier(
            @Value("${edupack.security.reset-base-url:http://localhost:4200/reset-password}") String resetBaseUrl) {
        this.resetBaseUrl = resetBaseUrl;
    }

    @Override
    public void sendResetLink(String email, String username, String token) {
        String link = resetBaseUrl + "?token=" + token;
        log.info("[PASSWORD RESET] user='{}' email='{}' — reset link: {}", username, email, link);
    }

}
