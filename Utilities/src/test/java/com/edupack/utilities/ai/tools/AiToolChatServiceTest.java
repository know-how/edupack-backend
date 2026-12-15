package com.edupack.utilities.ai.tools;

import com.edupack.utilities.ai.AiProviderClient;
import com.edupack.utilities.ai.audit.AiInteractionAuditService;
import com.edupack.utilities.ai.security.AiPiiRedactor;
import com.edupack.utilities.ai.security.AiQuotaService;
import com.edupack.utilities.ai.security.AiSecurityProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

class AiToolChatServiceTest {

    private final AiProviderClient providerClient = Mockito.mock(AiProviderClient.class);
    private final AiToolService toolService = Mockito.mock(AiToolService.class);
    private final AiInteractionAuditService auditService = Mockito.mock(AiInteractionAuditService.class);
    private final AiQuotaService quotaService = Mockito.mock(AiQuotaService.class);
    private final AiPiiRedactor piiRedactor = new AiPiiRedactor(new AiSecurityProperties());
    private final AiToolChatService chatService = new AiToolChatService(
            providerClient, toolService, new ObjectMapper(), auditService, quotaService, piiRedactor);

    private static AiProviderClient.ProviderStatus status() {
        return new AiProviderClient.ProviderStatus("ollama", "http://localhost:11434", "qwen3:4b", "nomic", true);
    }

    @Test
    void answersDirectlyWhenNoToolIsNeeded() {
        Mockito.when(toolService.toolsFor(any())).thenReturn(List.of());
        Mockito.when(providerClient.complete(anyString(), anyString()))
                .thenReturn("{\"answer\":\"There are 42 records.\"}");
        Mockito.when(providerClient.status()).thenReturn(status());

        AiToolChatService.ChatAnswer answer = chatService.chat("How many records?", null);

        assertThat(answer.answer()).isEqualTo("There are 42 records.");
        assertThat(answer.toolCalls()).isEmpty();
        assertThat(answer.model()).isEqualTo("qwen3:4b");
    }

    @Test
    void executesToolAndTracesTheCall() {
        AiToolDefinition definition = new AiToolDefinition(
                "list_modules", "List modules", "system", List.of());
        Mockito.when(toolService.toolsFor(any())).thenReturn(List.of(definition));
        Mockito.when(providerClient.complete(anyString(), anyString()))
                .thenReturn("{\"tool\":\"list_modules\",\"arguments\":{}}")
                .thenReturn("{\"answer\":\"HR and Financials are available.\"}");
        Mockito.when(toolService.invoke(any(), any()))
                .thenReturn(AiToolResult.ok("list_modules", List.of(
                        Map.of("module", "HR", "entities", 5, "readable", true))));
        Mockito.when(providerClient.status()).thenReturn(status());

        AiToolChatService.ChatAnswer answer = chatService.chat("What modules exist?", null);

        assertThat(answer.answer()).isEqualTo("HR and Financials are available.");
        assertThat(answer.toolCalls()).hasSize(1);
        assertThat(answer.toolCalls().get(0).tool()).isEqualTo("list_modules");
        assertThat(answer.toolCalls().get(0).success()).isTrue();
    }
}
