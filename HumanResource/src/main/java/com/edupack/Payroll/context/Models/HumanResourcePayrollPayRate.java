package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.services.commands.CreatePayRate;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.currency.context.Currency;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Date;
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
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany
    private List<HumanResourceEmployee> employee;

    @ManyToOne
    private HumanResourcePayrollPayPeriod payPeriod;

    private LocalDate effectiveDate;

    private Double payRate;

    private String payType;

    @ManyToOne
    private Currency currency;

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
