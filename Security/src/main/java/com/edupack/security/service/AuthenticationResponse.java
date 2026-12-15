package com.edupack.security.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticationResponse {

    private String jwtToken;
    private String refreshToken;
    private String tokenType;
    private boolean twoFactorRequired;
    private String challengeToken;
    private boolean mustChangePassword;
    private boolean twoFactorSetupRequired;
}
