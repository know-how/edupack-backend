package com.edupack.Payroll.context.Models;

import com.edupack.Payroll.context.services.commands.CreatePayPeriod;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.enums.Cycle;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Date;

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
public class HumanResourcePayrollPayPeriod extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate startDate;

    private LocalDate endDate;

    private LocalDate payDate;

    @Enumerated(EnumType.STRING)
    private Cycle periodType;

    public static HumanResourcePayrollPayPeriod fromCommand(CreatePayPeriod createPayPeriod) {
        if (createPayPeriod == null) {
            return null;
        }
        HumanResourcePayrollPayPeriod payPeriod = new HumanResourcePayrollPayPeriod();
        payPeriod.update(createPayPeriod);
        return payPeriod;
    }

    public void update(CreatePayPeriod createPayPeriod) {
        this.setStartDate(createPayPeriod.getStartDate());
        this.setEndDate(createPayPeriod.getEndDate());
        this.setPayDate(createPayPeriod.getPayDate());
        this.setPeriodType(createPayPeriod.getPeriodType());
    }
}
