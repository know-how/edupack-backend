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
@Table(name = "payment_plan_notice")
@Getter
@Setter
public class PaymentPlanNotice extends BaseEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private PaymentPlan plan;

    @Column(name = "notice_number", nullable = false)
    private Integer noticeNumber;

    @Column(name = "notice_initiator", length = 120)
    private String noticeInitiator;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;
}
