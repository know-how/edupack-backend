package com.edupack.utilities.ai.rag;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.utilities.ai.AiProviderClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Ingests a document into the AI knowledge corpus: extract text, chunk it,
 * embed each chunk with the configured provider and store the vectors.
 *
 * <p>Ingestion is idempotent by SHA-256: re-uploading the same bytes returns the
 * existing document instead of duplicating it.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiRagIngestionService {

    private final AiDocumentRepository documentRepository;
    private final AiDocumentChunkRepository chunkRepository;
    private final AiRagChunkStore chunkStore;
    private final AiDocumentExtractionService extractionService;
    private final AiProviderClient providerClient;
    private final AiRagProperties properties;

    public AiDocument ingest(MultipartFile file, String title, String module,
                             String visibility, String allowedRoles) {
        if (!properties.isEnabled()) {
            throw new InvalidRequestException("Document intelligence is disabled.");
        }
        if (file == null || file.isEmpty()) {
            throw new InvalidRequestException("A document file is required.");
        }
        if (file.getSize() > properties.getMaxUploadBytes()) {
            throw new InvalidRequestException("File exceeds the "
                    + (properties.getMaxUploadBytes() / (1024 * 1024)) + " MB limit.");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException exception) {
            throw new InvalidRequestException("Could not read the uploaded file.");
        }

        String hash = sha256(bytes);
        Optional<AiDocument> existing = documentRepository.findBySha256AndDeletedFalse(hash);
        if (existing.isPresent()) {
            return existing.get();
        }

        String filename = file.getOriginalFilename() == null ? "document" : file.getOriginalFilename();
        AiDocument document = new AiDocument();
        document.setTitle(title == null || title.isBlank() ? filename : title.trim());
        document.setFilename(filename);
        document.setContentType(file.getContentType());
        document.setModule(module == null || module.isBlank() ? null : module.trim());
        document.setVisibility(normalizeVisibility(visibility));
        document.setAllowedRoles(allowedRoles == null ? "" : allowedRoles.trim());
        document.setSha256(hash);
        document.setStatus("PROCESSING");
        document = documentRepository.save(document);

        try {
            String text = extractionService.extract(filename, bytes);
            List<String> chunks = chunk(text);
            if (chunks.isEmpty()) {
                throw new InvalidRequestException("No readable text chunks were produced.");
            }

            int stored = 0;
            Integer dimensions = null;
            String model = null;
            for (String chunk : chunks) {
                List<Double> embedding = providerClient.createEmbedding(chunk);
                if (embedding == null || embedding.isEmpty()) {
                    throw new InvalidRequestException("The embedding provider returned an empty vector.");
                }
                if (dimensions == null) {
                    dimensions = embedding.size();
                } else if (dimensions != embedding.size()) {
                    throw new InvalidRequestException(
                            "Embedding dimensions changed mid-document; check the provider configuration.");
                }
                model = providerClient.status().embeddingModel();
                chunkStore.saveChunk(document.getId(), stored, chunk, AiRagVectors.toLiteral(embedding));
                stored++;
            }

            document.setStatus("READY");
            document.setChunkCount(stored);
            document.setEmbeddingModel(model);
            document.setEmbeddingDimensions(dimensions);
            document.setErrorMessage(null);
            return documentRepository.save(document);
        } catch (RuntimeException exception) {
            log.error("AI document ingestion failed for '{}': {}", filename, exception.getMessage());
            document.setStatus("FAILED");
            document.setErrorMessage(truncate(exception.getMessage()));
            documentRepository.save(document);
            throw exception;
        }
    }

    public AiDocument reindex(Long documentId) {
        AiDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new InvalidRequestException("Document not found: " + documentId));
        List<AiDocumentChunk> chunks =
                chunkRepository.findByDocumentIdAndDeletedFalseOrderByChunkIndex(documentId);
        if (chunks.isEmpty()) {
            throw new InvalidRequestException("Document has no chunks to reindex.");
        }

        Integer dimensions = null;
        String model = null;
        for (AiDocumentChunk chunk : chunks) {
            List<Double> embedding = providerClient.createEmbedding(chunk.getContent());
            if (embedding == null || embedding.isEmpty()) {
                throw new InvalidRequestException("The embedding provider returned an empty vector.");
            }
            dimensions = embedding.size();
            model = providerClient.status().embeddingModel();
            chunkStore.reembed(chunk.getId(), AiRagVectors.toLiteral(embedding));
        }

        document.setStatus("READY");
        document.setEmbeddingModel(model);
        document.setEmbeddingDimensions(dimensions);
        document.setErrorMessage(null);
        return documentRepository.save(document);
    }

    public void softDelete(Long documentId) {
        AiDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new InvalidRequestException("Document not found: " + documentId));
        document.setDeleted(true);
        documentRepository.save(document);
        chunkStore.softDeleteChunks(documentId);
    }

    // ------------------------------------------------------------------
    // Chunking / hashing
    // ------------------------------------------------------------------

    private String normalizeVisibility(String visibility) {
        if (visibility == null || visibility.isBlank()) {
            return "PRIVATE";
        }
        String normalized = visibility.trim().toUpperCase();
        if (!Set.of("PRIVATE", "MODULE", "ALL").contains(normalized)) {
            throw new InvalidRequestException("Visibility must be PRIVATE, MODULE or ALL.");
        }
        return normalized;
    }

    private List<String> chunk(String text) {
        int size = Math.max(200, properties.getChunkSize());
        int overlap = Math.max(0, Math.min(properties.getChunkOverlap(), size / 2));
        int step = Math.max(1, size - overlap);

        List<String> chunks = new ArrayList<>();
        for (int start = 0; start < text.length()
                && chunks.size() < properties.getMaxChunksPerDocument(); start += step) {
            int end = Math.min(text.length(), start + size);
            String chunk = text.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }
            if (end >= text.length()) {
                break;
            }
        }
        return chunks;
    }

    private String sha256(byte[] bytes) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            StringBuilder builder = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                builder.append(String.format("%02x", value));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }

    private String truncate(String message) {
        if (message == null) {
            return "Unknown ingestion error.";
        }
        return message.length() <= 2000 ? message : message.substring(0, 2000);
    }
}
