package com.edupack.paymentplan.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.paymentplan.Models.Enums.InstallmentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.paymentplan.Models
 * @DATE : 06/28/2025
 */
@Entity
@Setter
@Getter
public class PaymentPlanInstallment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_plan_id")
    private PaymentPlan paymentPlan;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false)
    private BigDecimal amountDue;

    @Column(nullable = false)
    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InstallmentStatus status; // DUE, PAID, LATE, PARTIALLY_PAID

    private LocalDate lateFeeAppliedDate;
}
