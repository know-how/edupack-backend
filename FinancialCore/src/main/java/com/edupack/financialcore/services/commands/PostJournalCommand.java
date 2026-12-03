package com.edupack.financialcore.services.commands;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * Request payload for posting a balanced journal entry against an OPEN fiscal year.
 * Validation is performed inside {@code PostingService} so every rule violation
 * maps to a 400 (InvalidRequestException) regardless of bean-validation wiring.
 */
@Data
public class PostJournalCommand {

    private String entryNumber;

    private LocalDate entryDate;

    private String description;

    private Long fiscalYearId;

    /** e.g. INVOICE, RECEIPT, CREDIT_NOTE, MANUAL — recorded for audit + double-posting guard. */
    private String sourceDocumentType;

    private Long sourceDocumentId;

    private List<PostJournalLine> lines;
}
