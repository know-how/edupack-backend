package com.edupack.utilities.ai.rag;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.utilities.ai.AiProviderClient;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Cosine-similarity retrieval over the pgvector chunk store.
 *
 * <p>The query embedding must use the same provider/model as ingestion; mixing
 * dimensions fails loudly rather than returning nonsense.
 */
@Service
@RequiredArgsConstructor
public class AiRagRetrievalService {

    private final AiProviderClient providerClient;
    private final AiRagProperties properties;
    private final AiDocumentAccessService accessService;

    @PersistenceContext
    private EntityManager entityManager;

    public record RetrievedChunk(
            Long documentId,
            String title,
            String filename,
            int chunkIndex,
            String content,
            double distance
    ) {}

    public List<RetrievedChunk> retrieve(String question, String module,
                                         Integer requestedLimit, Authentication authentication) {
        String trimmed = question == null ? "" : question.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidRequestException("A question is required.");
        }

        Set<Long> allowedDocumentIds = accessService.readableDocumentIds(authentication);
        if (allowedDocumentIds != null && allowedDocumentIds.isEmpty()) {
            return List.of();
        }

        List<Double> embedding = providerClient.createEmbedding(trimmed);
        if (embedding == null || embedding.isEmpty()) {
            throw new InvalidRequestException("Could not embed the question.");
        }
        String vector = AiRagVectors.toLiteral(embedding);
        int limit = normalizeLimit(requestedLimit);

        boolean filterModule = module != null && !module.isBlank();
        boolean filterDocuments = allowedDocumentIds != null;
        StringBuilder sql = new StringBuilder("""
                select c.document_id, d.title, d.filename, c.chunk_index, c.content,
                       c.embedding <=> cast(:vector as vector) as distance
                from ai_document_chunk c
                join ai_document d on d.id = c.document_id
                where c.deleted = false and d.deleted = false and d.status = 'READY'
                """);
        if (filterModule) {
            sql.append(" and d.module = :module ");
        }
        if (filterDocuments) {
            sql.append(" and c.document_id in (:documentIds) ");
        }
        sql.append(" order by distance asc limit :limit");

        Query query = entityManager.createNativeQuery(sql.toString())
                .setParameter("vector", vector)
                .setParameter("limit", limit);
        if (filterModule) {
            query.setParameter("module", module.trim());
        }
        if (filterDocuments) {
            query.setParameter("documentIds", allowedDocumentIds);
        }

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();
        List<RetrievedChunk> chunks = new ArrayList<>(rows.size());
        for (Object[] row : rows) {
            chunks.add(new RetrievedChunk(
                    ((Number) row[0]).longValue(),
                    (String) row[1],
                    (String) row[2],
                    ((Number) row[3]).intValue(),
                    (String) row[4],
                    ((Number) row[5]).doubleValue()));
        }
        return chunks;
    }

    private int normalizeLimit(Integer requested) {
        int max = Math.max(1, properties.getMaxTopK());
        if (requested == null || requested <= 0) {
            return Math.min(Math.max(1, properties.getTopK()), max);
        }
        return Math.min(requested, max);
    }
}
