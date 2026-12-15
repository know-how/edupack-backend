package com.edupack.paymentplan.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "payment_plan_action")
@Getter
@Setter
public class PaymentPlanAction extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "plan_id")
    private PaymentPlan plan;

    @Column(name = "action_date")
    private LocalDate actionDate;

    @Column(name = "action", length = 64)
    private String action;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "actioned_by", length = 120)
    private String actionedBy;
}
