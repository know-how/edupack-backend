package com.edupack.security.api;

import com.edupack.security.service.passwordreset.PasswordResetConfirmRequest;
import com.edupack.security.service.passwordreset.PasswordResetRequest;
import com.edupack.security.service.passwordreset.PasswordResetResponse;
import com.edupack.security.service.passwordreset.PasswordResetService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@Tag(name = "Password Reset")
@RequestMapping("/auth/password-reset")
public class PasswordResetRestController {

    private final PasswordResetService passwordResetService;

    public PasswordResetRestController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/request")
    @Operation(summary = "Request a password reset link for an email address")
    public PasswordResetResponse requestReset(@RequestBody PasswordResetRequest request) {
        return passwordResetService.requestReset(request);
    }

    @PostMapping("/confirm")
    @Operation(summary = "Complete a password reset with the emailed token and a new password")
    public PasswordResetResponse confirmReset(@RequestBody PasswordResetConfirmRequest request) {
        return passwordResetService.confirmReset(request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", ex.getMessage()));
    }

}
