package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.JournalEntryLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JournalEntryLineRepository extends JpaRepository<JournalEntryLine, Long> {

    List<JournalEntryLine> findByJournalEntryIdOrderByLineNumberAsc(Long journalEntryId);
}
