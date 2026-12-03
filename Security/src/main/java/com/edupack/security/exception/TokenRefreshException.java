package com.edupack.security.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a refresh-token request fails in a way that should surface as a
 * clean HTTP status (400 bad request, 401 invalid/expired, 403 blacklisted)
 * instead of an opaque 500.
 */
public class TokenRefreshException extends RuntimeException {

    private final HttpStatus status;

    public TokenRefreshException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
