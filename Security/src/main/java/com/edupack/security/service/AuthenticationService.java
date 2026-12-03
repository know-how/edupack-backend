package com.edupack.security.service;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.edupack.security.exception.TokenRefreshException;
import com.edupack.security.jwt.JwtTokenUtil;
import com.edupack.security.jwt.JwtUserDetailsService;
import com.edupack.security.jwt.TokenBlacklistService;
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
import java.time.temporal.ChronoUnit;

@Service
public class AuthenticationService {

    private final TokenBlacklistService tokenBlacklistService;
    private final AuthenticationManager authenticationManager;

    private final JwtTokenUtil jwtTokenUtil;

    private final JwtUserDetailsService userDetailsService;

    @Autowired
    public AuthenticationService(TokenBlacklistService tokenBlacklistService,
            AuthenticationManager authenticationManager,
            JwtTokenUtil jwtTokenUtil,
            JwtUserDetailsService userDetailsService) {
        this.tokenBlacklistService = tokenBlacklistService;
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.userDetailsService = userDetailsService;
    }

    public AuthenticationResponse authenticate(AuthenticationRequest authenticationRequest) {

        authenticate(authenticationRequest.getUsername(), authenticationRequest.getPassword());

        final UserDetails userDetails = userDetailsService
                .loadUserByUsername(authenticationRequest.getUsername());

        final String token = jwtTokenUtil.generateToken(userDetails);
        final String refreshToken = jwtTokenUtil.generateRefreshToken(userDetails);

        return AuthenticationResponse.builder()
                .jwtToken(token)
                .refreshToken(refreshToken)
                .tokenType("Bearer ")
                .build();

    }

    public AuthenticationResponse refreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new TokenRefreshException(HttpStatus.BAD_REQUEST, "Refresh token is required");
        }

        // A blacklisted token is single-use and can never be presented again.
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

        // Rotate: the presented refresh token is now used up.
        tokenBlacklistService.blacklistToken(refreshToken, Instant.now().plus(3, ChronoUnit.DAYS));

        return AuthenticationResponse.builder()
                .jwtToken(jwtToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer ")
                .build();
    }

    /**
     * Logs out by blacklisting the refresh token so it can no longer be used to obtain new access tokens.
     */
    public void invalidateToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new TokenRefreshException(HttpStatus.BAD_REQUEST, "Refresh token is required");
        }
        tokenBlacklistService.blacklistToken(refreshToken, Instant.now().plus(3, ChronoUnit.DAYS));
    }

    /**
     * All auth failures (bad credentials, disabled account, unknown user) surface
     * through {@link TokenRefreshException} so the {@code TokenRefreshExceptionHandler}
     * returns the same JSON error contract the refresh/invalidate endpoints use.
     */
    private void authenticate(String username, String password) {

        try {

            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));

        } catch (AccountStatusException e) {
            // The User entity maps every status flag (isAccountNonLocked,
            // isAccountNonExpired, isCredentialsNonExpired) to the `enabled`
            // column, so a disabled account surfaces as a LockedException here
            // (checked before the password). Treat all account-status failures
            // as a 403.
            throw new TokenRefreshException(HttpStatus.FORBIDDEN, "User account is disabled");

        } catch (AuthenticationException e) {
            // Covers BadCredentialsException and friends; the
            // DaoAuthenticationProvider also wraps unknown-user lookups here.
            throw new TokenRefreshException(HttpStatus.UNAUTHORIZED, "Invalid username or password");

        }
    }

}
