package com.edupack.paymentplan.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.paymentplan.Models
 * @Date 22/7/2023
 */
@Getter
@Setter
@Entity
public class PaymentPlanHistory extends BaseEntity {
    /* Created by knowhow on 22/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private PaymentPlan paymentPlan;

    @OneToOne
    private HumanResourceEmployee employee;

    private String comment;
    private String outcome;
}
 