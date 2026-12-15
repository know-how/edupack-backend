package com.edupack.utilities.ai.rag;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** A source document in the AI knowledge corpus. */
@Entity
@Table(name = "ai_document")
@Data
@EqualsAndHashCode(callSuper = true)
public class AiDocument extends BaseEntity {

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 512)
    private String filename;

    @Column(name = "content_type", length = 128)
    private String contentType;

    @Column(length = 64)
    private String module;

    @Column(length = 64)
    private String source = "UPLOAD";

    @Column(nullable = false, length = 64)
    private String sha256;

    /** PENDING, PROCESSING, READY, FAILED. */
    @Column(nullable = false, length = 32)
    private String status = "PENDING";

    @Column(name = "error_message", length = 2000)
    private String errorMessage;

    @Column(name = "chunk_count", nullable = false)
    private int chunkCount = 0;

    @Column(name = "embedding_model", length = 160)
    private String embeddingModel;

    @Column(name = "embedding_dimensions")
    private Integer embeddingDimensions;

    /** PRIVATE (owner/admin), MODULE (module read authority) or ALL. */
    @Column(nullable = false, length = 20)
    private String visibility = "PRIVATE";

    /** Optional comma-separated authorities/roles that also grant access. */
    @Column(name = "allowed_roles", nullable = false, length = 1000)
    private String allowedRoles = "";
}
