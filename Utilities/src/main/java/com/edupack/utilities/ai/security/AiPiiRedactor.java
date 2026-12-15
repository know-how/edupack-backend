package com.edupack.utilities.ai.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

/**
 * Masks common PII before content leaves the application for the model.
 *
 * <p>Intentionally conservative: only high-confidence patterns are redacted so
 * legitimate figures (amounts, dates, percentages) are not destroyed.
 */
@Service
@RequiredArgsConstructor
public class AiPiiRedactor {

    private static final Pattern EMAIL =
            Pattern.compile("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}");
    private static final Pattern CARD =
            Pattern.compile("\\b\\d{13,19}\\b");
    private static final Pattern PHONE_WITH_PREFIX =
            Pattern.compile("\\+\\d[\\d\\s\\-()]{8,}\\d");
    private static final Pattern NATIONAL_ID =
            Pattern.compile("\\b\\d{2}[\\-\\s]?\\d{6,7}[\\-\\s]?[A-Za-z]\\d{2}\\b");

    private final AiSecurityProperties properties;

    public String redact(String text) {
        if (text == null || text.isBlank() || !properties.isRedactPii()) {
            return text;
        }
        String redacted = EMAIL.matcher(text).replaceAll("[email redacted]");
        redacted = CARD.matcher(redacted).replaceAll("[card redacted]");
        redacted = PHONE_WITH_PREFIX.matcher(redacted).replaceAll("[phone redacted]");
        redacted = NATIONAL_ID.matcher(redacted).replaceAll("[id redacted]");
        return redacted;
    }
}
