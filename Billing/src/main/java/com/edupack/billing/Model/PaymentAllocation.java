package com.edupack.billing.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financialcore.Model.JournalEntry;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Maps the V3 {@code payment_allocation} table (Flyway V3__student_billing.sql).
 * How a receipt/payment is applied to invoices. payment_method per schema CHECK:
 * CASH | BANK_TRANSFER | POS | CARD | ECOCASH | ONEMONEY | ZIPIT | PAYNOW |
 * MUKURU | OTHER. The partial unique index {@code uk_payment_allocation_source}
 * (DB-level, V3) prevents allocating the same source payment twice.
 */
@Entity
@Table(name = "payment_allocation", uniqueConstraints = @UniqueConstraint(name = "uk_payment_allocation_number", columnNames = "allocation_number"))
@Data
@EqualsAndHashCode(callSuper = true)
public class PaymentAllocation extends BaseEntity {

    @Column(name = "allocation_number", nullable = false, length = 50)
    private String allocationNumber;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "student_account_id", nullable = false)
    private StudentAccount studentAccount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount = BigDecimal.ZERO;

    /** e.g. RECEIPT, PAYMENT_GATEWAY — recorded for audit + double-allocation guard. */
    @Column(name = "source_document_type", length = 50)
    private String sourceDocumentType;

    @Column(name = "source_document_id")
    private Long sourceDocumentId;

    /** FK -> receipt.id (V10): the cashier document that produced this allocation. */
    @Column(name = "receipt_id")
    private Long receiptId;

    /** FK -> journal_entry.id (FinancialCore table, kept as plain id). */
    @Column(name = "journal_entry_id")
    private Long journalEntryId;

    @Column(length = 500)
    private String notes;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JournalEntry journalEntry;

    @JsonProperty("journalEntry")
    public Map<String, Object> journalEntrySummary() {
        if (journalEntry == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", journalEntry.getId());
        map.put("entryNumber", journalEntry.getEntryNumber());
        map.put("status", journalEntry.getStatus());
        map.put("entryDate", journalEntry.getEntryDate());
        return map;
    }
}
