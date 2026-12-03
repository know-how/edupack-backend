package com.edupack.billing.services.commands;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateCreditNoteCommand {

    private Long studentAccountId;

    private Long invoiceId;

    /** OVERCHARGE | WITHDRAWAL | DISCOUNT | CORRECTION */
    private String reason;

    private LocalDate noteDate;

    private String currency = "USD";

    private BigDecimal totalAmount;

    private Long approvedBy;
}
