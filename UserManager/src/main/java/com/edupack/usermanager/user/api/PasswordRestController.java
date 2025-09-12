package com.edupack.usermanager.user.api;

import com.edupack.usermanager.user.service.password.ForgotPasswordContext;
import com.edupack.usermanager.user.service.password.ResetPasswordContext;
import com.edupack.usermanager.user.service.password.UpdatePasswordContext;
import com.edupack.usermanager.user.service.password.UserPasswordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@Tag(name = "User Management")
@RequestMapping("/v1/user")
public class PasswordRestController {

    private final UserPasswordService userPasswordService;

    public PasswordRestController(UserPasswordService userPasswordService) {
        this.userPasswordService = userPasswordService;
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Forgot Password")
    public void forgotPassword(@RequestBody ForgotPasswordContext forgotPasswordContext) {
        userPasswordService.forgotPassword(forgotPasswordContext);
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset Password")
    public void resetPassword(@RequestBody ResetPasswordContext resetPasswordContext) {
        userPasswordService.resetPassword(resetPasswordContext);
    }

    @PostMapping("/update-password")
    @Operation(summary = "Update Password")
    public void forgotPassword(@RequestBody UpdatePasswordContext updatePasswordContext, Principal principal) {
        updatePasswordContext.setUsername(principal.getName());
        userPasswordService.changePassword(updatePasswordContext);
    }

}
