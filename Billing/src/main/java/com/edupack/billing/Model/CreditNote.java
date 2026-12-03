package com.edupack.billing.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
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

/**
 * Maps the V3 {@code credit_note} table (Flyway V3__student_billing.sql).
 * Reverses overcharges / grants credits against an invoice.
 * reason per schema CHECK: OVERCHARGE | WITHDRAWAL | DISCOUNT | CORRECTION.
 * Status per schema CHECK: DRAFT | APPROVED | POSTED | VOID | REVERSED.
 */
@Entity
@Table(name = "credit_note", uniqueConstraints = @UniqueConstraint(name = "uk_credit_note_number", columnNames = "credit_note_number"))
@Data
@EqualsAndHashCode(callSuper = true)
public class CreditNote extends BaseEntity {

    @Column(name = "credit_note_number", nullable = false, length = 50)
    private String creditNoteNumber;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "student_account_id", nullable = false)
    private StudentAccount studentAccount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    @Column(nullable = false, length = 20)
    private String reason;

    @Column(name = "note_date", nullable = false)
    private LocalDate noteDate;

    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String status = "DRAFT";

    /** FK -> users.id (cross-module, kept as plain id). */
    @Column(name = "approved_by")
    private Long approvedBy;

    /** FK -> journal_entry.id (FinancialCore table, kept as plain id). */
    @Column(name = "journal_entry_id")
    private Long journalEntryId;
}
