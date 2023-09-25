package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeBaseSalary;
import com.edupack.commons.jpa.BaseEntity;
import com.edupack.enums.PayrollStatus;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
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

    @OneToMany
    private List<HumanResourcePayrollEarnings> earnings;

    @OneToMany
    private List<HumanResourcePayrollDeductions> deductions;

    private Double netSalary;
}
