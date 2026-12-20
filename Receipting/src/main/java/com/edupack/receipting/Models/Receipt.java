package com.edupack.receipting.Models;

import com.edupack.billing.Model.StudentAccount;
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
 * Maps the V10 {@code receipt} table (Flyway V10__receipting.sql).
 * A receipt is the cashier document that captures a payment against a student
 * account. One receipt = one balanced journal (DR Bank, CR AR) posted through
 * PostingService; the per-invoice allocation detail lives in V3
 * {@code payment_allocation} rows linked via {@code receipt_id}.
 * Status per schema CHECK: GENERATED | POSTED | CANCELLED | REFUNDED.
 */
@Entity
@Table(name = "receipt", uniqueConstraints = @UniqueConstraint(name = "uk_receipt_number", columnNames = "receipt_number"))
@Data
@EqualsAndHashCode(callSuper = true)
public class Receipt extends BaseEntity {

    @Column(name = "receipt_number", nullable = false, length = 50)
    private String receiptNumber;

    /** FK -> student_account.id (Billing table, kept as plain id). */
    @Column(name = "student_account_id", nullable = false)
    private Long studentAccountId;

    @Column(name = "payer_name", length = 255)
    private String payerName;

    @Column(name = "receipt_date", nullable = false)
    private LocalDate receiptDate;

    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /** CASH | BANK_TRANSFER | POS | CARD | ECOCASH | ONEMONEY | ZIPIT | PAYNOW | MUKURU | OTHER */
    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod;

    @Column(name = "payment_reference", length = 100)
    private String paymentReference;

    @Column(name = "bank_deposit_account", length = 100)
    private String bankDepositAccount;

    @Column(nullable = false, length = 20)
    private String status = "GENERATED";

    /** FK -> journal_entry.id (FinancialCore table, kept as plain id). */
    @Column(name = "journal_entry_id")
    private Long journalEntryId;

    @Column(length = 500)
    private String remarks;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_account_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private StudentAccount studentAccount;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JournalEntry journalEntry;

    @JsonProperty("studentAccount")
    public Map<String, Object> studentAccountSummary() {
        if (studentAccount == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", studentAccount.getId());
        map.put("accountNumber", studentAccount.getAccountNumber());
        map.put("currency", studentAccount.getCurrency());
        map.put("status", studentAccount.getStatus());
        map.put("label", studentAccount.getAccountNumber());
        Map<String, Object> student = studentAccount.studentSummary();
        if (student != null) map.put("student", student);
        Map<String, Object> campus = studentAccount.campusSummary();
        if (campus != null) map.put("campus", campus);
        return map;
    }

    @JsonProperty("journalEntry")
    public Map<String, Object> journalEntrySummary() {
        if (journalEntry == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", journalEntry.getId());
        map.put("entryNumber", journalEntry.getEntryNumber());
        map.put("status", journalEntry.getStatus());
        map.put("entryDate", journalEntry.getEntryDate());
        map.put("fiscalYear", journalEntry.fiscalYearSummary());
        map.put("fiscalPeriod", journalEntry.fiscalPeriodSummary());
        return map;
    }
}
