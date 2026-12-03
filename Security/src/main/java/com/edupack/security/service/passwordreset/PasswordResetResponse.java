package com.edupack.security.service.passwordreset;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetResponse {

    private String message;

    /**
     * Only populated in dev/test environments where SMTP is not wired up,
     * so the reset flow can be exercised end-to-end.
     */
    private String resetToken;

}
