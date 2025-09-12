package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Models
 * @DATE : 09/07/2025-20:29
 */

@Entity
@Getter
@Setter
public class HumanResourcePayrollPayslip extends BaseEntity {
    @ManyToOne(optional = false)
    @JoinColumn(name = "payroll_id")
    private HumanResourcePayroll payroll;

    @ManyToOne(optional = false)
    @JoinColumn(name = "employee_id")
    private HumanResourceEmployee employee;

    private Double grossEarnings = 0.0;
    private Double preTaxDeductions = 0.0;
    private Double taxableIncome = 0.0;
    private Double taxAmount = 0.0;
    private Double postTaxDeductions = 0.0;
    private Double netPay = 0.0;
    private Double totalContributions = 0.0; // Employee + Company

    // A payslip owns its line items. Cascade makes management easier.
    @OneToMany(mappedBy = "payslip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HumanResourcePayrollItem> payrollItems = new ArrayList<>();

    public void addPayrollItem(HumanResourcePayrollItem item) {
        this.payrollItems.add(item);
        item.setPayslip(this);
    }
}
