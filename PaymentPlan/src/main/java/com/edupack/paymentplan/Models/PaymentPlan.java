package com.edupack.paymentplan.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.paymentplan.Models.Enums.PaymentPlanStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.paymentplan.Models
 * @Date 22/7/2023
 */
@Entity
@Getter
@Setter
public class PaymentPlan extends BaseEntity {
    /* Created by knowhow on 22/7/2023 */


    @ManyToOne
    @JoinColumn(name = "customer_id")
    private PaymentPlanCustomerDetails customer;

    private Double totalAmount;

    private Double installmentAmount;

    // @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate startDate;

    // @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private PaymentPlanStatus status;

    @ManyToOne
    private PaymentPlanApprovalStage stage;

    @OneToMany(mappedBy = "paymentPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dueDate ASC")
    private List<PaymentPlanInstallment> installments = new ArrayList<>();
}
 