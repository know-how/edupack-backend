package com.edupack.security.api;

import com.edupack.security.exception.TokenRefreshException;
import com.edupack.security.service.AuthenticationRequest;
import com.edupack.security.service.AuthenticationResponse;
import com.edupack.security.service.AuthenticationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;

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
    public AuthenticationResponse createAuthenticationToken(@RequestBody AuthenticationRequest authenticationRequest,
                                                            HttpServletRequest servletRequest) {
        return authenticationService.authenticate(authenticationRequest,
                clientIp(servletRequest), servletRequest.getHeader("User-Agent"));
    }

    @PostMapping(value = "/2fa/verify")
    @Operation(summary = "Complete a two-factor challenge")
    public AuthenticationResponse verifyTwoFactor(@RequestBody TwoFactorVerifyRequest request,
                                                  HttpServletRequest servletRequest) {
        return authenticationService.verifyTwoFactor(request.challengeToken(), request.code(),
                clientIp(servletRequest), servletRequest.getHeader("User-Agent"));
    }

    public record TwoFactorVerifyRequest(String challengeToken, String code) {
    }

    @PostMapping(value = "/token/refresh")
    @Operation(summary = "Refresh authentication token")
    public ResponseEntity<AuthenticationResponse> refreshToken(@RequestBody String body) {
        AuthenticationResponse response = authenticationService.refreshToken(extractToken(body));
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/token/invalidate")
    @Operation(summary = "Logout")
    public ResponseEntity<Map<String, String>> invalidate(@RequestBody String body) {
        authenticationService.invalidateToken(extractToken(body));
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

    /**
     * The refresh/invalidate endpoints accept the JWT either as the raw request body
     * (text/plain, used by the Angular client) or as a JSON object
     * {"refreshToken": "..."} / {"refresh_token": "..."}. Spring binds the raw body to
     * {@code String}, so a JSON payload would otherwise be treated as the token itself
     * and fail verification with "JWT is invalid!".
     */
    private String extractToken(String body) {
        if (body == null || body.isBlank()) {
            throw new TokenRefreshException(HttpStatus.BAD_REQUEST, "Refresh token is required");
        }
        String trimmed = body.trim();
        if (trimmed.startsWith("{")) {
            try {
                JsonNode node = new ObjectMapper().readTree(trimmed);
                JsonNode token = node.has("refreshToken") ? node.get("refreshToken") : node.get("refresh_token");
                if (token == null || token.asText().isBlank()) {
                    throw new TokenRefreshException(HttpStatus.BAD_REQUEST, "refreshToken is required");
                }
                return token.asText();
            } catch (JsonProcessingException e) {
                throw new TokenRefreshException(HttpStatus.BAD_REQUEST, "Invalid request body");
            }
        }
        return trimmed;
    }

    private String clientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

}
