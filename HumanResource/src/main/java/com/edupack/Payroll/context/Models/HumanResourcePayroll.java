package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeBaseSalary;
import com.edupack.Payroll.context.services.commands.CreatePayroll;
import com.edupack.commons.jpa.BaseEntity;
import com.edupack.enums.PayrollStatus;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;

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
    @JoinColumn(name = "salary_id")
    private HumanResourceEmployeeBaseSalary baseSalary;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private HumanResourceEmployee employee;


    @OneToMany
    private List<HumanResourcePayrollEarning> earnings;

    @OneToMany
    private List<HumanResourcePayrollDeduction> deductions;

    private Double netSalary;

    public static HumanResourcePayroll fromCommand(CreatePayroll createPayroll){
        if (createPayroll == null){
            return null;
        }
        HumanResourcePayroll humanResourcePayroll = new HumanResourcePayroll();
        humanResourcePayroll.update(createPayroll);
        return humanResourcePayroll;
    }

    public void update(CreatePayroll updatePayroll){
        this.setStatus(updatePayroll.getStatus());
        this.setNetSalary(updatePayroll.getNetSalary());
    }
}
