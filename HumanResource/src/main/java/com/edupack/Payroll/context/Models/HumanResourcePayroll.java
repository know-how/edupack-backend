package com.edupack.Payroll.context.Models;

import com.edupack.Payroll.context.services.commands.CreatePayroll;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.enums.PayrollStatus;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.models
 * @Date 25/09/2023
 */
@Entity
@Getter
@Setter
public class HumanResourcePayroll extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private PayrollStatus status;

    @ManyToOne
    @JoinColumn(name = "pay_period_id")
    private HumanResourcePayrollPayPeriod payPeriod;

    private LocalDate payrollDate;

    public static HumanResourcePayroll fromCommand(CreatePayroll createPayroll) {
        if (createPayroll == null){
            return null;
        }
        HumanResourcePayroll payroll = new HumanResourcePayroll();
        payroll.update(createPayroll);
        return payroll;
    }

    public void update(CreatePayroll createPayroll) {
        this.setPayrollDate(createPayroll.getPayrollDate());
        this.setStatus(createPayroll.getStatus());
    }
}
