package com.edupack.security.service.passwordreset;

import lombok.Data;

@Data
public class PasswordResetConfirmRequest {

    private String token;

    private String newPassword;

}
