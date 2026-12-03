package com.edupack.receipting.services.commands;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Payload for capturing a payment as a receipt. The payment is allocated across
 * one or more of the student's invoices; the sum of the allocation amounts must
 * equal {@code totalAmount}. If {@code allocations} is empty, the payment is
 * applied in full to {@code invoiceId} (when provided) or waterfalled across the
 * student's outstanding invoices (oldest due first).
 */
@Data
public class CaptureReceiptCommand {

    private Long studentAccountId;

    /** Optional single-invoice target when {@code allocations} is not provided. */
    private Long invoiceId;

    private String payerName;

    private LocalDate receiptDate;

    private String currency = "USD";

    private BigDecimal totalAmount;

    /** CASH | BANK_TRANSFER | POS | CARD | ECOCASH | ONEMONEY | ZIPIT | PAYNOW | MUKURU | OTHER */
    private String paymentMethod;

    private String paymentReference;

    private String bankDepositAccount;

    private String remarks;

    private List<AllocationLine> allocations;

    @Data
    public static class AllocationLine {
        private Long invoiceId;
        private BigDecimal amount;
    }
}
