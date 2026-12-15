package com.edupack.utilities.ai.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AI security controls.
 *
 * <p>Redaction applies at the model boundary: the provider sees masked emails,
 * card numbers, phone numbers and national IDs, while authorised users of the
 * direct tool APIs still receive the raw data.
 */
@Component
@ConfigurationProperties(prefix = "ai.security")
@Getter
@Setter
public class AiSecurityProperties {

    /** Mask PII before content is sent to the model. */
    private boolean redactPii = true;

    /** Max AI interactions per actor per day; 0 = unlimited. */
    private int dailyRequestLimit = 0;

    /** Estimated token budget per actor per day; 0 = unlimited. */
    private long dailyTokenLimit = 0;
}
