package com.edupack.utilities.ai.rag;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Persists chunks and writes their pgvector embeddings. Embedding writes happen
 * in their own short transaction so remote embedding calls never hold a long
 * database transaction open.
 */
@Service
@RequiredArgsConstructor
public class AiRagChunkStore {

    private final AiDocumentChunkRepository chunkRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public AiDocumentChunk saveChunk(Long documentId, int chunkIndex, String content, String vectorLiteral) {
        AiDocumentChunk chunk = new AiDocumentChunk();
        chunk.setDocumentId(documentId);
        chunk.setChunkIndex(chunkIndex);
        chunk.setContent(content);
        chunk.setTokenCount(Math.max(1, content.length() / 4));
        chunk = chunkRepository.save(chunk);
        updateVector(chunk.getId(), vectorLiteral);
        return chunk;
    }

    @Transactional
    public void reembed(Long chunkId, String vectorLiteral) {
        updateVector(chunkId, vectorLiteral);
    }

    @Transactional
    public void softDeleteChunks(Long documentId) {
        entityManager.createNativeQuery(
                        "update ai_document_chunk set deleted = true where document_id = :documentId")
                .setParameter("documentId", documentId)
                .executeUpdate();
    }

    private void updateVector(Long chunkId, String vectorLiteral) {
        entityManager.createNativeQuery(
                        "update ai_document_chunk set embedding = cast(:vector as vector) where id = :id")
                .setParameter("vector", vectorLiteral)
                .setParameter("id", chunkId)
                .executeUpdate();
    }
}
