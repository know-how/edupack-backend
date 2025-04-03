package com.edupack.paymentplan.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.paymentplan.Models.Enums.PaymentPlantFrequency;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.paymentplan.Models
 * @Date 22/7/2023
 */

@Entity
@Getter
@Setter
public class PaymentPlanSchedules extends BaseEntity {
    /* Created by knowhow on 22/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private AdmissionStudent admissionsStudent;

    @Enumerated(EnumType.STRING)
    private PaymentPlantFrequency frequency;

    private Double amount;
    private Integer duration;
    private Double late_fees;
}
 