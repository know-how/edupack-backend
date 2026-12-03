package com.edupack.security.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converts {@link TokenRefreshException} into a JSON error body carrying the
 * real HTTP status (400/401/403), matching the shape used by the commons
 * {@code GlobalExceptionHandler} so the frontend can rely on
 * {@code error.status} / {@code error.message}.
 */
@RestControllerAdvice
public class TokenRefreshExceptionHandler {

    @ExceptionHandler(TokenRefreshException.class)
    public ResponseEntity<Map<String, Object>> handleTokenRefresh(TokenRefreshException ex, HttpServletRequest request) {
        return buildBody(ex.getStatus(), ex.getMessage(), request);
    }

    /**
     * Malformed or missing login/refresh bodies (e.g. empty {@code @RequestBody})
     * keep the same JSON contract instead of falling through to the generic 500.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableBody(HttpMessageNotReadableException ex,
            HttpServletRequest request) {
        return buildBody(HttpStatus.BAD_REQUEST, "Malformed or missing request body", request);
    }

    private ResponseEntity<Map<String, Object>> buildBody(HttpStatus status, String message,
            HttpServletRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        body.put("path", request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}
