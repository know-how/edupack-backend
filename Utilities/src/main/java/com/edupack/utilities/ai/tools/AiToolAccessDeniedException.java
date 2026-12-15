package com.edupack.utilities.ai.tools;

/**
 * Raised when the authenticated caller is not allowed to read the module that
 * owns a requested entity. Mapped to HTTP 403 by the global exception handler.
 */
public class AiToolAccessDeniedException extends RuntimeException {

    public AiToolAccessDeniedException(String message) {
        super(message);
    }
}
