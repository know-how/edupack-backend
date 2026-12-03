package com.edupack.security.service.passwordreset;

/**
 * Delivers a password reset link to the requesting user. The default
 * implementation logs the link (dev/demo); a production SMTP provider can
 * replace it by supplying its own {@code @Service} implementation.
 */
public interface PasswordResetNotifier {

    void sendResetLink(String email, String username, String token);

}
