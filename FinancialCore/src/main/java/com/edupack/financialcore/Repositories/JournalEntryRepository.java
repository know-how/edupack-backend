package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {

    boolean existsBySourceDocumentTypeAndSourceDocumentIdAndStatus(String sourceDocumentType, Long sourceDocumentId, String status);

    Optional<JournalEntry> findByEntryNumber(String entryNumber);

    long countByStatus(String status);

    @Query("select coalesce(sum(l.debitAmount), 0) from JournalEntryLine l where l.journalEntry.status = :status")
    java.math.BigDecimal sumDebitsByStatus(String status);

    @Query("select coalesce(sum(l.creditAmount), 0) from JournalEntryLine l where l.journalEntry.status = :status")
    java.math.BigDecimal sumCreditsByStatus(String status);

    java.util.List<JournalEntry> findTop10ByOrderByCreatedDateDesc();
}
