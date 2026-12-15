package com.edupack.utilities.ai;

import com.edupack.utilities.ai.rag.AiRagProperties;
import com.edupack.utilities.ai.security.AiSecurityProperties;
import com.edupack.utilities.ai.tools.AiToolProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class AiSettingsServiceTest {

    private AiSettingsService service() {
        return new AiSettingsService(
                mock(JdbcTemplate.class),
                new ObjectMapper(),
                new AiRagProperties(),
                new AiToolProperties(),
                new AiProviderProperties(),
                new AiSecurityProperties());
    }

    @Test
    void emptyPatchIsRejected() {
        assertThat(service().validateOnly(Map.of())).isNotEmpty();
    }

    @Test
    void unknownSettingIsRejected() {
        assertThat(service().validateOnly(Map.of("not.a.setting", 1)))
                .anyMatch(error -> error.contains("Unknown setting"));
    }

    @Test
    void validIntegerWithinRangeIsAccepted() {
        assertThat(service().validateOnly(Map.of("ai.rag.top-k", 8))).isEmpty();
    }

    @Test
    void integerOutsideRangeIsRejected() {
        assertThat(service().validateOnly(Map.of("ai.rag.top-k", 999))).isNotEmpty();
    }

    @Test
    void booleanTextIsAccepted() {
        assertThat(service().validateOnly(Map.of("ai.provider.health-enabled", "false"))).isEmpty();
    }

    @Test
    void nonNumericIntegerIsRejected() {
        assertThat(service().validateOnly(Map.of("ai.rag.chunk-size", "large"))).isNotEmpty();
    }
}
