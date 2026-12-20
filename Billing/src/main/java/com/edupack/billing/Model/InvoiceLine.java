package com.edupack.billing.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.Models.FeeStructureItem;
import com.edupack.financialcore.Model.CostCenter;
import com.edupack.financialcore.Model.LedgerAccount;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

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

    /** Legacy column kept for backward compatibility with manual invoice payloads. */
    @Column(name = "fee_item_id")
    private Long feeItemId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fee_structure_item_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FeeStructureItem feeStructureItem;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fee_item_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FeeItem feeItem;

    @JsonProperty("feeStructureItem")
    public java.util.Map<String, Object> feeStructureItemSummary() {
        if (feeStructureItem == null) return null;
        java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
        map.put("id", feeStructureItem.getId());
        map.put("amount", feeStructureItem.getAmount());
        map.put("mandatory", feeStructureItem.getMandatory());
        map.put("billingFrequency", feeStructureItem.getBillingFrequency() == null ? null : feeStructureItem.getBillingFrequency().name());
        map.put("feeItem", feeStructureItem.feeItemSummary());
        return map;
    }

    @JsonProperty("feeItem")
    public java.util.Map<String, Object> feeItemSummary() {
        if (feeStructureItem != null && feeStructureItem.getFeeItem() != null) {
            return feeStructureItem.feeItemSummary();
        }
        if (feeItem == null) return null;
        java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
        map.put("id", feeItem.getId());
        map.put("name", feeItem.getName());
        map.put("code", feeItem.getFeeCode());
        map.put("category", feeItem.getCategory() == null ? null : feeItem.getCategory().name());
        map.put("glAccount", feeItem.glAccountSummary());
        return map;
    }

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

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gl_revenue_account_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private LedgerAccount glRevenueAccount;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_center_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private CostCenter costCenter;

    @JsonProperty("glRevenueAccount")
    public Map<String, Object> glRevenueAccountSummary() {
        if (glRevenueAccount == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", glRevenueAccount.getId());
        map.put("accountNumber", glRevenueAccount.getAccountNumber());
        map.put("accountName", glRevenueAccount.getAccountName());
        map.put("accountType", glRevenueAccount.getAccountType());
        map.put("label", glRevenueAccount.getAccountNumber() + " - " + glRevenueAccount.getAccountName());
        return map;
    }

    @JsonProperty("costCenter")
    public Map<String, Object> costCenterSummary() {
        if (costCenter == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", costCenter.getId());
        map.put("code", costCenter.getCode());
        map.put("name", costCenter.getName());
        map.put("label", costCenter.getCode() + " - " + costCenter.getName());
        return map;
    }
}
