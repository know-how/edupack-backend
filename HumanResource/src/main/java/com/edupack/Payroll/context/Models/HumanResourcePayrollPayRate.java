package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.Models.enums.PayRateType;
import com.edupack.Payroll.context.services.commands.CreatePayRate;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Models
 * @DATE : 01/22/2025
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class HumanResourcePayrollPayRate extends BaseEntity {

    @OneToMany
    private List<HumanResourceEmployee> employee;

    @ManyToOne
    private HumanResourcePayrollPayPeriod payPeriod;

    private LocalDate effectiveDate;

    @Column(precision = 19, scale = 4)
    private BigDecimal payRate;

    @Enumerated(EnumType.STRING)
    private PayRateType payType;

    @ManyToOne
    private SystemCurrency systemCurrency;

    private Boolean isActive;

    public static HumanResourcePayrollPayRate fromCommand(CreatePayRate createPayRate){
        if (createPayRate == null) {
            return null;
        }
        HumanResourcePayrollPayRate payRate = new HumanResourcePayrollPayRate();
        payRate.update(createPayRate);
        return payRate;
    }

    public void update(CreatePayRate createPayRate) {
        this.setEffectiveDate(createPayRate.getEffectiveDate());
        this.setPayRate(createPayRate.getPayRate());
        this.setPayType(createPayRate.getPayType());
        this.setIsActive(createPayRate.getIsActive());

    }
}
