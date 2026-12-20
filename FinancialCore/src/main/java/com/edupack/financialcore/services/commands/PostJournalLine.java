package com.edupack.financialcore.services.commands;

import lombok.Data;

import java.math.BigDecimal;

/**
 * One leg of a journal entry. Exactly one of {@code debitAmount} / {@code creditAmount}
 * must be greater than zero (enforced both here and by the schema {@code ck_jel_one_leg}).
 */
@Data
public class PostJournalLine {

    private Long ledgerAccountId;

    private Long costCenterId;

    /** Optional campus dimension (organisation-structure campus). */
    private Long campusId;

    private BigDecimal debitAmount = BigDecimal.ZERO;

    private BigDecimal creditAmount = BigDecimal.ZERO;

    private String narration;

    /** Optional transaction currency; defaults to the configured base currency. */
    private String currency;
}
