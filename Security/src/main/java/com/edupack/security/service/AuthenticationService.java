package com.edupack.security.service;

import com.edupack.security.jwt.JwtTokenUtil;
import com.edupack.security.jwt.JwtUserDetailsService;
import com.edupack.security.jwt.TokenBlacklistService;
import com.edupack.usermanager.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;
import org.springframework.security.core.GrantedAuthority;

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

    public AuthenticationResponse authenticate(AuthenticationRequest authenticationRequest) throws Exception {

        authenticate(authenticationRequest.getUsername(), authenticationRequest.getPassword());

        final UserDetails userDetails = userDetailsService
                .loadUserByUsername(authenticationRequest.getUsername());

        final String token = jwtTokenUtil.generateToken(userDetails);
        final String refreshToken = jwtTokenUtil.generateRefreshToken(userDetails);

        RoleDto roleDto = null;
        if (userDetails instanceof com.edupack.usermanager.user.model.User) {
            com.edupack.usermanager.user.model.User user = (com.edupack.usermanager.user.model.User) userDetails;
            var role = user.getRole();
            roleDto = RoleDto.builder()
                    .name(role != null ? role.getName() : null)
                    .description(role != null ? role.getDescription() : null)
                    .authorities(userDetails.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.toSet()))
                    .build();
        }

        return AuthenticationResponse.builder()
                .jwtToken(token)
                .refreshToken(refreshToken)
                .tokenType("Bearer ")
                .roleMatrix(roleDto)
                .build();

    }

    public AuthenticationResponse refreshToken(String refreshToken) {
        try {
            final String username = jwtTokenUtil.extractUsername(refreshToken);
            final UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // Check if the token is blacklisted
            if (tokenBlacklistService.isBlacklisted(refreshToken)) {
                throw new RuntimeException("Refresh token is blacklisted");
            }

            if (jwtTokenUtil.isTokenValid(refreshToken, userDetails)) {
                final String jwtToken = jwtTokenUtil.generateToken(userDetails);
                final String refresh_token = jwtTokenUtil.generateRefreshToken(userDetails);

                // Blacklist the current refresh token
                tokenBlacklistService.blacklistToken(refreshToken, Instant.now().plus(3, ChronoUnit.DAYS));

                RoleDto roleDto = null;
                if (userDetails instanceof com.edupack.usermanager.user.model.User) {
                    com.edupack.usermanager.user.model.User user = (com.edupack.usermanager.user.model.User) userDetails;
                    var role = user.getRole();
                    roleDto = RoleDto.builder()
                            .name(role != null ? role.getName() : null)
                            .description(role != null ? role.getDescription() : null)
                            .authorities(userDetails.getAuthorities().stream()
                                    .map(GrantedAuthority::getAuthority)
                                    .collect(Collectors.toSet()))
                            .build();
                }

                return AuthenticationResponse.builder()
                        .jwtToken(jwtToken)
                        .refreshToken(refresh_token)
                        .tokenType("Bearer ")
                        .roleMatrix(roleDto)
                        .build();
            }
            throw new RuntimeException("Invalid token");
        } catch (Exception ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    private void authenticate(String username, String password) throws Exception {

        try {

            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));

        } catch (DisabledException e) {

            throw new Exception("USER DISABLED", e);

        } catch (BadCredentialsException e) {

            throw new Exception("INVALID CREDENTIALS", e);

        }
    }

}
