package com.edupack.utilities.ai.rag;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** A chunk of a source document, with its embedding stored in pgvector. */
@Entity
@Table(name = "ai_document_chunk")
@Data
@EqualsAndHashCode(callSuper = true)
public class AiDocumentChunk extends BaseEntity {

    @Column(name = "document_id", nullable = false)
    private Long documentId;

    @Column(name = "chunk_index", nullable = false)
    private int chunkIndex;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "token_count")
    private Integer tokenCount;
}
