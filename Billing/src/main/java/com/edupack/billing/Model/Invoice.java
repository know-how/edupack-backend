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
 * Maps the V3 {@code invoice} table (Flyway V3__student_billing.sql).
 * Status per schema CHECK: DRAFT | ISSUED | PARTIALLY_PAID | PAID | VOID | CREDITED.
 * One invoice per student per billing run is enforced by the partial unique
 * index {@code uk_invoice_run_student} (DB-level, V3).
 */
@Entity
@Table(name = "invoice", uniqueConstraints = @UniqueConstraint(name = "uk_invoice_number", columnNames = "invoice_number"))
@Data
@EqualsAndHashCode(callSuper = true)
public class Invoice extends BaseEntity {

    @Column(name = "invoice_number", nullable = false, length = 50)
    private String invoiceNumber;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "student_account_id", nullable = false)
    private StudentAccount studentAccount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "billing_run_id")
    private BillingRun billingRun;

    /** FK -> fiscal_year.id (FinancialCore table, kept as plain id). */
    @Column(name = "fiscal_year_id", nullable = false)
    private Long fiscalYearId;

    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "discount_total", nullable = false, precision = 19, scale = 4)
    private BigDecimal discountTotal = BigDecimal.ZERO;

    @Column(name = "tax_total", nullable = false, precision = 19, scale = 4)
    private BigDecimal taxTotal = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "total_paid", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalPaid = BigDecimal.ZERO;

    @Column(name = "total_credited", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalCredited = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String status = "DRAFT";

    /** FK -> users.id (cross-module, kept as plain id). */
    @Column(name = "issued_by")
    private Long issuedBy;

    @Column(columnDefinition = "text")
    private String notes;
}
