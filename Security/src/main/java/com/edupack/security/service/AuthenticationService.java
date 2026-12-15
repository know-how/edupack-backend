package com.edupack.security.service;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.edupack.security.exception.TokenRefreshException;
import com.edupack.security.jwt.JwtTokenUtil;
import com.edupack.security.jwt.JwtUserDetailsService;
import com.edupack.security.jwt.TokenBlacklistService;
import com.edupack.security.management.models.SecurityPolicy;
import com.edupack.security.management.models.UserSecurityProfile;
import com.edupack.security.management.services.SecurityAuditService;
import com.edupack.security.management.services.SecurityPolicyService;
import com.edupack.security.management.services.SecuritySessionService;
import com.edupack.security.management.services.TwoFactorService;
import com.edupack.security.management.services.UserSecurityProfileService;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class AuthenticationService {

    private final TokenBlacklistService tokenBlacklistService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final JwtUserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final UserSecurityProfileService profileService;
    private final SecurityPolicyService policyService;
    private final SecuritySessionService sessionService;
    private final SecurityAuditService auditService;
    private final TwoFactorService twoFactorService;

    @Autowired
    public AuthenticationService(TokenBlacklistService tokenBlacklistService,
                                 AuthenticationManager authenticationManager,
                                 JwtTokenUtil jwtTokenUtil,
                                 JwtUserDetailsService userDetailsService,
                                 UserRepository userRepository,
                                 UserSecurityProfileService profileService,
                                 SecurityPolicyService policyService,
                                 SecuritySessionService sessionService,
                                 SecurityAuditService auditService,
                                 TwoFactorService twoFactorService) {
        this.tokenBlacklistService = tokenBlacklistService;
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
        this.profileService = profileService;
        this.policyService = policyService;
        this.sessionService = sessionService;
        this.auditService = auditService;
        this.twoFactorService = twoFactorService;
    }

    public AuthenticationResponse authenticate(AuthenticationRequest authenticationRequest) {
        return authenticate(authenticationRequest, null, null);
    }

    public AuthenticationResponse authenticate(AuthenticationRequest authenticationRequest,
                                               String ipAddress, String userAgent) {
        String username = authenticationRequest.getUsername();
        SecurityPolicy policy = policyService.getPolicy();
        User user = userRepository.findByUsername(username).orElse(null);

        if (user != null) {
            UserSecurityProfile profile = profileService.getOrCreate(user);
            if (profile.getLockedUntil() != null && profile.getLockedUntil().isAfter(LocalDateTime.now())) {
                auditService.log("LOGIN_BLOCKED", "WARN", user, username, ipAddress, userAgent,
                        "Login blocked while account is locked");
                throw new TokenRefreshException(HttpStatus.FORBIDDEN,
                        "Account is temporarily locked. Try again later.");
            }
        }

        try {
            authenticate(username, authenticationRequest.getPassword());
        } catch (TokenRefreshException ex) {
            profileService.markFailedLogin(username, policy);
            auditService.log("LOGIN_FAILED", "WARN", user, username, ipAddress, userAgent,
                    "Invalid login attempt");
            throw ex;
        }

        final UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        User authenticatedUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new TokenRefreshException(HttpStatus.UNAUTHORIZED, "User not found"));
        UserSecurityProfile profile = profileService.markLoginSuccess(authenticatedUser, ipAddress, userAgent);

        if (profile.isTwoFactorEnabled()) {
            String challenge = twoFactorService.createChallenge(username);
            auditService.log("LOGIN_2FA_CHALLENGE", "INFO", authenticatedUser, username, ipAddress, userAgent,
                    "Password accepted; two-factor verification required");
            return AuthenticationResponse.builder()
                    .twoFactorRequired(true)
                    .challengeToken(challenge)
                    .build();
        }

        return issueTokens(userDetails, authenticatedUser, profile, ipAddress, userAgent);
    }

    public AuthenticationResponse verifyTwoFactor(String challengeToken, String code,
                                                  String ipAddress, String userAgent) {
        String username = twoFactorService.consumeChallenge(challengeToken);
        if (username == null) {
            throw new TokenRefreshException(HttpStatus.UNAUTHORIZED,
                    "The two-factor challenge expired. Sign in again.");
        }
        if (!twoFactorService.verifyForUser(username, code)) {
            auditService.log("LOGIN_2FA_FAILED", "WARN", null, username, ipAddress, userAgent,
                    "Incorrect two-factor verification code");
            throw new TokenRefreshException(HttpStatus.UNAUTHORIZED, "Invalid verification code.");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new TokenRefreshException(HttpStatus.UNAUTHORIZED, "User not found"));
        UserSecurityProfile profile = profileService.getOrCreate(user);
        return issueTokens(userDetails, user, profile, ipAddress, userAgent);
    }

    public AuthenticationResponse refreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new TokenRefreshException(HttpStatus.BAD_REQUEST, "Refresh token is required");
        }

        if (tokenBlacklistService.isBlacklisted(refreshToken)) {
            throw new TokenRefreshException(HttpStatus.FORBIDDEN,
                    "Refresh token has been blacklisted. Please sign in again.");
        }

        final String username;
        try {
            username = jwtTokenUtil.extractUsername(refreshToken);
        } catch (JWTVerificationException ex) {
            throw new TokenRefreshException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
        }

        final UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException ex) {
            throw new TokenRefreshException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
        }

        if (!jwtTokenUtil.isTokenValid(refreshToken, userDetails)) {
            throw new TokenRefreshException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
        }

        final String jwtToken = jwtTokenUtil.generateToken(userDetails);
        final String newRefreshToken = jwtTokenUtil.generateRefreshToken(userDetails);

        tokenBlacklistService.blacklistToken(refreshToken, Instant.now().plus(3, ChronoUnit.DAYS));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new TokenRefreshException(HttpStatus.UNAUTHORIZED, "User not found"));
        sessionService.recordLogin(user, jwtToken, null, null);

        return AuthenticationResponse.builder()
                .jwtToken(jwtToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer ")
                .mustChangePassword(profileService.getOrCreate(user).isMustChangePassword())
                .build();
    }

    public void invalidateToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new TokenRefreshException(HttpStatus.BAD_REQUEST, "Refresh token is required");
        }
        tokenBlacklistService.blacklistToken(refreshToken, Instant.now().plus(3, ChronoUnit.DAYS));
    }

    private AuthenticationResponse issueTokens(UserDetails userDetails, User user,
                                               UserSecurityProfile profile,
                                               String ipAddress, String userAgent) {
        final String token = jwtTokenUtil.generateToken(userDetails);
        final String refreshToken = jwtTokenUtil.generateRefreshToken(userDetails);
        sessionService.recordLogin(user, token, ipAddress, userAgent);

        SecurityPolicy policy = policyService.getPolicy();
        boolean expired = profileService.isPasswordExpired(profile, policy.getPasswordExpiryDays());
        if (expired) {
            profile.setMustChangePassword(true);
        }

        auditService.log("LOGIN_SUCCESS", "INFO", user, user.getUsername(), ipAddress, userAgent,
                "User signed in");

        return AuthenticationResponse.builder()
                .jwtToken(token)
                .refreshToken(refreshToken)
                .tokenType("Bearer ")
                .mustChangePassword(profile.isMustChangePassword() || expired)
                .twoFactorSetupRequired(policy.isForceTwoFactor() && !profile.isTwoFactorEnabled())
                .build();
    }

    private void authenticate(String username, String password) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (AccountStatusException e) {
            throw new TokenRefreshException(HttpStatus.FORBIDDEN, "User account is disabled");
        } catch (AuthenticationException e) {
            throw new TokenRefreshException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
    }
}
