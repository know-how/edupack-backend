package com.edupack.billing.services.commands;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreatePaymentAllocationCommand {

    private Long studentAccountId;

    private Long invoiceId;

    /** CASH | BANK_TRANSFER | POS | CARD | ECOCASH | ONEMONEY | ZIPIT | PAYNOW | MUKURU | OTHER */
    private String paymentMethod;

    private LocalDate paymentDate;

    private String currency = "USD";

    private BigDecimal amount;

    /** e.g. RECEIPT, PAYMENT_GATEWAY — recorded for audit + double-allocation guard. */
    private String sourceDocumentType;

    private Long sourceDocumentId;

    private String notes;
}
