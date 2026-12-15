package com.edupack.utilities.ai;

import com.edupack.utilities.ai.audit.AiInteractionAuditService;
import com.edupack.utilities.ai.security.AiPiiRedactor;
import com.edupack.utilities.ai.security.AiQuotaService;
import com.edupack.utilities.ai.security.AiSecurityProperties;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AiSearchServiceTest {

    private final AiProviderClient providerClient = mock(AiProviderClient.class);
    private final AiProviderSettingsService settingsService = mock(AiProviderSettingsService.class);
    private final AiInteractionAuditService auditService = mock(AiInteractionAuditService.class);
    private final AiQuotaService quotaService = mock(AiQuotaService.class);
    private final AiPiiRedactor piiRedactor = new AiPiiRedactor(new AiSecurityProperties());
    private final AiSearchService service =
            new AiSearchService(providerClient, settingsService, auditService, quotaService, piiRedactor);

    @Test
    void searchRanksIndexedKnowledgeByEmbeddingSimilarity() {
        when(providerClient.createEmbedding("Student record"))
                .thenReturn(List.of(1.0, 0.0));
        when(providerClient.createEmbedding("find a student"))
                .thenReturn(List.of(0.8, 0.6));

        service.indexEntity("student-1", "Student record");

        List<AiSearchService.SearchResult> results = service.search("find a student", 5);

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().id()).isEqualTo("student-1");
        assertThat(results.getFirst().score()).isCloseTo(0.8, org.assertj.core.data.Offset.offset(0.0001));
    }

    @Test
    void chatUsesRetrievedKnowledgeAndReturnsSources() {
        when(providerClient.createEmbedding("course details"))
                .thenReturn(List.of(1.0, 0.0));
        when(providerClient.createEmbedding("which course is available"))
                .thenReturn(List.of(1.0, 0.0));
        when(providerClient.complete(anyString(), anyString())).thenReturn("Course details answer.");
        when(providerClient.status()).thenReturn(
                new AiProviderClient.ProviderStatus("openai-compatible", "https://example.test/v1",
                        "chat-model", "embedding-model", true)
        );

        service.indexEntity("course-1", "Course: Biology");

        AiSearchService.ChatResponse response = service.chat("which course is available", 5);

        assertThat(response.answer()).isEqualTo("Course details answer.");
        assertThat(response.model()).isEqualTo("chat-model");
        assertThat(response.sources()).extracting(AiSearchService.SearchResult::id).containsExactly("course-1");
        verify(providerClient).complete(
                contains("Answer using only the supplied knowledge context"),
                contains("Course: Biology")
        );
    }

    @Test
    void chatDoesNotCallModelWhenKnowledgeIndexIsEmpty() {
        when(providerClient.status()).thenReturn(
                new AiProviderClient.ProviderStatus("openai-compatible", "https://example.test/v1",
                        "chat-model", "embedding-model", false)
        );

        AiSearchService.ChatResponse response = service.chat("question", 5);

        assertThat(response.answer()).contains("don't have indexed knowledge");
        assertThat(response.sources()).isEmpty();
        verify(providerClient, never()).createEmbedding(anyString());
        verify(providerClient, never()).complete(anyString(), anyString());
    }
}
