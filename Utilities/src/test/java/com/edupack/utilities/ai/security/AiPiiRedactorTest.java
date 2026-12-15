package com.edupack.utilities.ai.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AiPiiRedactorTest {

    private final AiSecurityProperties properties = new AiSecurityProperties();
    private final AiPiiRedactor redactor = new AiPiiRedactor(properties);

    @Test
    void redactsEmailAddresses() {
        String result = redactor.redact("Contact john.doe@example.com for details.");
        assertThat(result).doesNotContain("john.doe@example.com").contains("[email redacted]");
    }

    @Test
    void redactsCardNumbers() {
        String result = redactor.redact("Card 4111111111111111 on file.");
        assertThat(result).doesNotContain("4111111111111111").contains("[card redacted]");
    }

    @Test
    void redactsPrefixedPhoneNumbers() {
        String result = redactor.redact("Call +263 77 123 4567 now.");
        assertThat(result).doesNotContain("+263 77 123 4567").contains("[phone redacted]");
    }

    @Test
    void leavesFinancialFiguresIntact() {
        assertThat(redactor.redact("The budget is 2000000 and the rate is 12.5%."))
                .contains("2000000")
                .contains("12.5%");
    }

    @Test
    void disabledRedactionReturnsOriginal() {
        properties.setRedactPii(false);
        String text = "Contact john.doe@example.com";
        assertThat(redactor.redact(text)).isEqualTo(text);
    }
}
