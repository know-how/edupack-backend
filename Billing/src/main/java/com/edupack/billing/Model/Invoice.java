package com.edupack.billing.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.feesmanagement.Models.FeeStructure;
import com.edupack.financialcore.Model.FiscalYear;
import com.edupack.usermanager.user.model.User;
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

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fee_structure_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FeeStructure feeStructure;

    @Column(name = "fee_structure_version")
    private Integer feeStructureVersion;

    @JsonProperty("feeStructure")
    public java.util.Map<String, Object> feeStructureSummary() {
        if (feeStructure == null) return null;
        java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
        map.put("id", feeStructure.getId());
        map.put("name", feeStructure.getName());
        map.put("version", feeStructure.getStructureVersion());
        map.put("status", feeStructure.getStatus() == null ? null : feeStructure.getStatus().name());
        map.put("program", feeStructure.programSummary());
        map.put("academicYear", feeStructure.academicYearSummary());
        map.put("currency", feeStructure.currencySummary());
        return map;
    }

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

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fiscal_year_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FiscalYear fiscalYear;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issued_by", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User issuedByUser;

    @JsonProperty("fiscalYear")
    public Map<String, Object> fiscalYearSummary() {
        if (fiscalYear == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", fiscalYear.getId());
        map.put("yearName", fiscalYear.getYearName());
        map.put("status", fiscalYear.getStatus());
        map.put("startDate", fiscalYear.getStartDate());
        map.put("endDate", fiscalYear.getEndDate());
        map.put("label", fiscalYear.getYearName()
                + (fiscalYear.getStatus() == null ? "" : " (" + fiscalYear.getStatus() + ")"));
        return map;
    }

    @JsonProperty("issuedByUser")
    public Map<String, Object> issuedByUserSummary() {
        if (issuedByUser == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", issuedByUser.getId());
        map.put("username", issuedByUser.getUsername());
        map.put("label", issuedByUser.getUsername());
        return map;
    }
}
