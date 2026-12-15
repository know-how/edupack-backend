package com.edupack.paymentplan.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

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
}
