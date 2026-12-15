package com.edupack.utilities.ai.rag;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Configuration for the document-intelligence (RAG) pipeline. */
@Component
@ConfigurationProperties(prefix = "ai.rag")
@Getter
@Setter
public class AiRagProperties {

    private boolean enabled = true;

    /** Characters per chunk. */
    private int chunkSize = 1000;

    /** Characters of overlap between adjacent chunks. */
    private int chunkOverlap = 150;

    /** Default number of chunks retrieved for a question. */
    private int topK = 6;

    /** Hard cap on retrieved chunks. */
    private int maxTopK = 12;

    /** Safety cap on chunks ingested per document. */
    private int maxChunksPerDocument = 500;

    /** Maximum upload size in bytes (default 20 MB). */
    private long maxUploadBytes = 20L * 1024 * 1024;
}
