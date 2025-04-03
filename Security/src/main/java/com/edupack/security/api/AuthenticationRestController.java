package com.edupack.security.api;

import com.edupack.security.service.AuthenticationRequest;
import com.edupack.security.service.AuthenticationResponse;
import com.edupack.security.service.AuthenticationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@Tag(name = "Authentication")
@RequestMapping("/auth")
public class AuthenticationRestController {

    private final AuthenticationService authenticationService;

    public AuthenticationRestController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping(value = "/authenticate")
    @Operation(summary = "Create an Authentication token or Login")
    public AuthenticationResponse createAuthenticationToken(@RequestBody AuthenticationRequest authenticationRequest) throws Exception {
        return authenticationService.authenticate(authenticationRequest);
    }

    @PostMapping(value = "/token/refresh")
    @Operation(summary = "Refresh authentication token")
    public ResponseEntity<AuthenticationResponse> refreshToken(@RequestBody String refresh_token) throws Exception {
        AuthenticationResponse response = authenticationService.refreshToken(refresh_token);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/token/invalidate")
    @Operation(summary = "Logout")
    public ResponseEntity<AuthenticationResponse> invalidate(@RequestBody String refresh_token) throws Exception {
        AuthenticationResponse response = authenticationService.refreshToken(refresh_token);
        return ResponseEntity.ok(response);
    }

}
