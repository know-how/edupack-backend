package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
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

    @Column(precision = 19, scale = 4)
    private BigDecimal grossEarnings = BigDecimal.ZERO;
    @Column(precision = 19, scale = 4)
    private BigDecimal preTaxDeductions = BigDecimal.ZERO;
    @Column(precision = 19, scale = 4)
    private BigDecimal taxableIncome = BigDecimal.ZERO;
    @Column(precision = 19, scale = 4)
    private BigDecimal taxAmount = BigDecimal.ZERO;
    @Column(precision = 19, scale = 4)
    private BigDecimal postTaxDeductions = BigDecimal.ZERO;
    @Column(precision = 19, scale = 4)
    private BigDecimal netPay = BigDecimal.ZERO;
    @Column(precision = 19, scale = 4)
    private BigDecimal totalContributions = BigDecimal.ZERO; // Employee + Company

    // A payslip owns its line items. Cascade makes management easier.
    @OneToMany(mappedBy = "payslip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HumanResourcePayrollItem> payrollItems = new ArrayList<>();

    public void addPayrollItem(HumanResourcePayrollItem item) {
        this.payrollItems.add(item);
        item.setPayslip(this);
    }
}
