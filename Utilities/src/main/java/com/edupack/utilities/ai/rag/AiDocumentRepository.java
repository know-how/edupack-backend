package com.edupack.utilities.ai.rag;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AiDocumentRepository extends JpaRepository<AiDocument, Long> {

    Optional<AiDocument> findBySha256AndDeletedFalse(String sha256);

    List<AiDocument> findByDeletedFalseOrderByCreatedDateDesc();

    List<AiDocument> findByDeletedFalseAndModuleOrderByCreatedDateDesc(String module);
}
