package com.edupack.utilities.ai.rag;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiDocumentChunkRepository extends JpaRepository<AiDocumentChunk, Long> {

    List<AiDocumentChunk> findByDocumentIdAndDeletedFalseOrderByChunkIndex(Long documentId);
}
