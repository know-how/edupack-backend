package com.edupack.paymentplan.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "payment_plan_config")
@Getter
@Setter
public class PaymentPlanConfig extends BaseEntity {

    @Column(name = "number_of_plans")
    private Integer numberOfPlans = 1;

    @Column(name = "first_notice_days")
    private Integer firstNoticeDays;

    @Column(name = "second_notice_days")
    private Integer secondNoticeDays;

    @Column(name = "summon_days")
    private Integer summonDays;
}
