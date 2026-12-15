package com.edupack.paymentplan.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "payment_plan_tariff",
        uniqueConstraints = @UniqueConstraint(name = "uk_payment_plan_tariff_code", columnNames = "tariff_code"))
@Getter
@Setter
public class PaymentPlanTariff extends BaseEntity {

    @Column(name = "tariff_code", nullable = false, length = 64)
    private String tariffCode;

    @Column(name = "tariff_name", nullable = false, length = 120)
    private String tariffName;

    @Column(name = "min_amount", precision = 19, scale = 2)
    private BigDecimal minAmount;

    @Column(name = "max_period")
    private Integer maxPeriod;
}
