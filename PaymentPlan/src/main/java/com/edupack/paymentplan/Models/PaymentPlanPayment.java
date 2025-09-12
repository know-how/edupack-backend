package com.edupack.paymentplan.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.commons.payments.PaymentStatus;
import com.edupack.parameters.paymentMethod.Models.PaymentMethod;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashSet;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.paymentplan.Models
 * @DATE : 06/28/2025
 */
@Entity
@Getter
@Setter
public class PaymentPlanPayment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AdmissionStudent studentProfile;

    @Column(nullable = false)
    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private PaymentMethod paymentMethod; // CREDIT_CARD, ACH, WIRE

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status; // PENDING, SUCCEEDED, FAILED, REFUNDED

    private String gatewayTransactionId; // The ID from Stripe, PayPal, etc.
    private String gatewayResponse; // Store the raw response for debugging

    // How this payment was applied to various charges
    @OneToMany(mappedBy = "payment", cascade = CascadeType.ALL)
    private Set<PaymentPlanPaymentAllocation> allocations = new HashSet<>();
}
