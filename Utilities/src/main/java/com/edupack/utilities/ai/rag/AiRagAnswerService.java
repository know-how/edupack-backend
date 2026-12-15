package com.edupack.utilities.ai.rag;

import com.edupack.utilities.ai.AiProviderClient;
import com.edupack.utilities.ai.audit.AiInteractionAuditService;
import com.edupack.utilities.ai.security.AiPiiRedactor;
import com.edupack.utilities.ai.security.AiQuotaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Grounded question answering over the document corpus.
 *
 * <p>Security: retrieval is scoped to documents the caller may read, quotas are
 * enforced before any provider call, and context is PII-redacted before it is
 * sent to the model. When retrieval returns nothing the model is never called.
 * Every interaction is audited.
 */
@Service
@RequiredArgsConstructor
public class AiRagAnswerService {

    private static final String NO_CONTEXT =
            "I could not find any relevant information in the knowledge base to answer that question. "
                    + "Upload the relevant documents, rephrase the question, or ask about another topic.";

    private static final String SYSTEM_PROMPT = """
            You are Edupack's document assistant. Answer ONLY from the retrieved context below.
            If the context does not contain the answer, say clearly that you could not find it in the knowledge base.
            Never invent facts, names, figures, dates or policies.
            Do not mention chunk numbers, document ids, embeddings or the retrieval process.
            Be concise and professional.
            """;

    private final AiRagRetrievalService retrievalService;
    private final AiProviderClient providerClient;
    private final AiInteractionAuditService auditService;
    private final AiQuotaService quotaService;
    private final AiPiiRedactor piiRedactor;

    public record Citation(
            Long documentId,
            String title,
            String filename,
            int chunkIndex,
            String text,
            double distance
    ) {}

    public record RagAnswer(
            String answer,
            List<Citation> citations,
            String provider,
            String model,
            Double confidence,
            boolean grounded
    ) {}

    public RagAnswer ask(String question, String module, Integer limit) {
        return ask(question, module, limit, SecurityContextHolder.getContext().getAuthentication());
    }

    public RagAnswer ask(String question, String module, Integer limit, Authentication authentication) {
        quotaService.enforce(authentication);
        long startedAt = System.currentTimeMillis();
        try {
            RagAnswer answer = doAsk(question, module, limit, authentication);
            auditService.record(new AiInteractionAuditService.Interaction(
                    "RAG_ASK",
                    actor(authentication),
                    question,
                    answer.answer(),
                    answer.provider(),
                    answer.model(),
                    null,
                    null,
                    answer.citations().size(),
                    answer.confidence(),
                    System.currentTimeMillis() - startedAt,
                    true,
                    null));
            return answer;
        } catch (RuntimeException exception) {
            auditService.record(new AiInteractionAuditService.Interaction(
                    "RAG_ASK",
                    actor(authentication),
                    question,
                    null, null, null, null, null, null, null,
                    System.currentTimeMillis() - startedAt,
                    false,
                    exception.getMessage()));
            throw exception;
        }
    }

    private RagAnswer doAsk(String question, String module, Integer limit,
                            Authentication authentication) {
        List<AiRagRetrievalService.RetrievedChunk> chunks =
                retrievalService.retrieve(question, module, limit, authentication);
        AiProviderClient.ProviderStatus status = providerClient.status();

        if (chunks.isEmpty()) {
            return new RagAnswer(NO_CONTEXT, List.of(), status.provider(),
                    "no-knowledge-found", 0.0, false);
        }

        String context = buildContext(chunks);
        String answer = providerClient.complete(
                SYSTEM_PROMPT,
                "Question:\n" + piiRedactor.redact(question.trim())
                        + "\n\nRetrieved context:\n" + context);

        List<Citation> citations = chunks.stream()
                .map(chunk -> new Citation(
                        chunk.documentId(),
                        chunk.title(),
                        chunk.filename(),
                        chunk.chunkIndex(),
                        chunk.content(),
                        chunk.distance()))
                .toList();

        double averageDistance = chunks.stream()
                .mapToDouble(AiRagRetrievalService.RetrievedChunk::distance)
                .average()
                .orElse(2.0);
        double confidence = Math.max(0.0, Math.min(1.0, 1.0 - averageDistance / 2.0));

        return new RagAnswer(answer, citations, status.provider(), status.chatModel(), confidence, true);
    }

    private String buildContext(List<AiRagRetrievalService.RetrievedChunk> chunks) {
        StringBuilder builder = new StringBuilder();
        int index = 1;
        for (AiRagRetrievalService.RetrievedChunk chunk : chunks) {
            builder.append("[source ").append(index++).append("] ")
                    .append(chunk.title()).append(" (").append(chunk.filename()).append(")\n")
                    .append(piiRedactor.redact(chunk.content())).append("\n\n");
        }
        return builder.toString();
    }

    private String actor(Authentication authentication) {
        if (authentication != null && authentication.getName() != null) {
            return authentication.getName();
        }
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        return current == null || current.getName() == null ? "system" : current.getName();
    }
}
