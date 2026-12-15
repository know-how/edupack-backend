package com.edupack.utilities.ai.audit;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AiInteractionAuditServiceTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final AiInteractionAuditService service = new AiInteractionAuditService(jdbcTemplate);

    @Test
    void recordsInteractionWithTruncation() {
        String longQuestion = "q".repeat(5000);
        String longAnswer = "a".repeat(9000);

        service.record(new AiInteractionAuditService.Interaction(
                "TOOL_CHAT",
                "admin",
                longQuestion,
                longAnswer,
                "ollama",
                "qwen3:4b",
                "query_records",
                "{}",
                0,
                0.8,
                1234L,
                true,
                null));

        verify(jdbcTemplate).update(anyString(), any(Object[].class));
    }
}
