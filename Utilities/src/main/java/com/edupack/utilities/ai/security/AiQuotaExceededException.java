package com.edupack.utilities.ai.security;

/** Raised when an actor exceeds a configured AI usage quota. Mapped to HTTP 429. */
public class AiQuotaExceededException extends RuntimeException {

    public AiQuotaExceededException(String message) {
        super(message);
    }
}
