package com.edupack.paymentplan.Model;

import com.edupack.billing.Model.StudentAccount;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.receipting.Models.Receipt;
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
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "payment_plan_reversal",
        uniqueConstraints = @UniqueConstraint(name = "uk_payment_plan_reversal_receipt", columnNames = "receipt_number"))
@Getter
@Setter
public class PaymentPlanReversal extends BaseEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private PaymentPlan plan;

    @Column(name = "account_number", length = 64)
    private String accountNumber;

    @Column(name = "date_paid")
    private LocalDate datePaid;

    @Column(name = "amount", precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "receipt_number", nullable = false, length = 64)
    private String receiptNumber;

    @Column(name = "purpose", length = 255)
    private String purpose;

    @Column(name = "approved_by", length = 120)
    private String approvedBy;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_number", referencedColumnName = "account_number", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private StudentAccount studentAccount;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_number", referencedColumnName = "receipt_number", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Receipt receipt;

    @JsonProperty("studentAccount")
    public Map<String, Object> studentAccountSummary() {
        if (studentAccount == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", studentAccount.getId());
        map.put("accountNumber", studentAccount.getAccountNumber());
        map.put("label", studentAccount.getAccountNumber());
        return map;
    }

    @JsonProperty("receipt")
    public Map<String, Object> receiptSummary() {
        if (receipt == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", receipt.getId());
        map.put("receiptNumber", receipt.getReceiptNumber());
        map.put("status", receipt.getStatus());
        map.put("totalAmount", receipt.getTotalAmount());
        map.put("receiptDate", receipt.getReceiptDate());
        map.put("label", receipt.getReceiptNumber());
        return map;
    }
}
