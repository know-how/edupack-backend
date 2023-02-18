package com.edupack.security.service;

import lombok.Data;

@Data
public class AuthenticationResponse {

    private final String jwtToken;

}
