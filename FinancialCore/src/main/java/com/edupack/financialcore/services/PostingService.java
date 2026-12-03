package com.edupack.financialcore.services;

import com.edupack.financialcore.Model.JournalEntry;
import com.edupack.financialcore.Model.JournalEntryLine;
import com.edupack.financialcore.services.commands.PostJournalCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * General-ledger posting on the V2/V3 financial schema.
 * Posting is atomic: journal header + lines + ledger balance updates happen in one
 * transaction, and the journal is only ever created in POSTED state.
 */
public interface PostingService {

    /**
     * Validates the command (fiscal-year-open guard, balanced journal, one-leg-per-line,
     * source-document uniqueness) and posts the journal atomically.
     *
     * @return the persisted, POSTED journal entry
     */
    JournalEntry post(PostJournalCommand command);

    JournalEntry findById(Long id);

    Page<JournalEntry> findAll(Pageable pageable);

    List<JournalEntryLine> findLines(Long journalEntryId);
}
