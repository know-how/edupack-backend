package com.edupack.receipting.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import com.edupack.parameters.currency.context.Models.Money;
import com.edupack.paymentplan.Models.PaymentPlanInstallment;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.paymentplan.Models
 * @DATE : 06/29/2025
 */
@Entity
@Getter
@Setter
public class ReceiptingPaymentAllocation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_id", nullable = false)
    private ReceiptingReceipt receipt;

    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "student_bill_id")
    // private StudentBill studentBill; // Can be allocated to a student bill

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_plan_installment_id")
    private PaymentPlanInstallment paymentPlanInstallment; // Can be allocated to a specific installment

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "allocated_amount", precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "allocated_currency"))
    })
    private Money allocatedAmount;

    private String remarks;

}
