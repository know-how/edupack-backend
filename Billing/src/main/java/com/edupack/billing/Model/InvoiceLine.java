package com.edupack.billing.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * Maps the V3 {@code invoice_line} table (Flyway V3__student_billing.sql).
 * Each charge on an invoice. line_type per schema CHECK: TUITION | HOSTEL |
 * REGISTRATION | GRADUATION | LIBRARY | LAB | OTHER.
 */
@Entity
@Table(name = "invoice_line")
@Data
@EqualsAndHashCode(callSuper = true)
public class InvoiceLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    /** FK -> fee structure item id (cross-module, kept as plain id; nullable). */
    @Column(name = "fee_item_id")
    private Long feeItemId;

    @Column(name = "line_number", nullable = false)
    private Integer lineNumber;

    @Column(name = "line_type", nullable = false, length = 30)
    private String lineType = "OTHER";

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal quantity = BigDecimal.ONE;

    @Column(name = "unit_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal unitAmount = BigDecimal.ZERO;

    @Column(name = "discount_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "line_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal lineAmount = BigDecimal.ZERO;

    /** FK -> ledger_account.id (FinancialCore table, kept as plain id). */
    @Column(name = "gl_revenue_account_id")
    private Long glRevenueAccountId;

    /** FK -> cost_center.id (FinancialCore table, kept as plain id). */
    @Column(name = "cost_center_id")
    private Long costCenterId;

    @Column(nullable = false)
    private boolean refundable = false;
}
