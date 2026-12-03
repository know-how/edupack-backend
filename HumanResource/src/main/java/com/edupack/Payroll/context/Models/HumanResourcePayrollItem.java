package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.services.commands.CreatePayrollItem;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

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
public class HumanResourcePayrollItem extends BaseEntity {


//    @ManyToOne
//    @JoinColumn(name = "payroll_id")
//    private HumanResourcePayroll payroll;

    @ManyToOne(optional = false)
    @JoinColumn(name = "payslip_id")
    private HumanResourcePayrollPayslip payslip;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private HumanResourceEmployee employee;


    @ManyToOne
    @JoinColumn(name = "pay_component_id")
    private HumanResourcePayrollPayComponent payComponent;

    @Column(precision = 19, scale = 4)
    private BigDecimal amount;
    private Double quantity;
    private Boolean isTaxable;

    public static HumanResourcePayrollItem fromCommand(CreatePayrollItem createPayrollItem){
        if (createPayrollItem == null){
            return null;
        }
        HumanResourcePayrollItem payrollItem = new HumanResourcePayrollItem();
        payrollItem.update(createPayrollItem);
        return payrollItem;
    }

    public void update(CreatePayrollItem createPayrollItem) {
        this.setAmount(createPayrollItem.getAmount());
        this.setQuantity(createPayrollItem.getQuantity());
        this.setIsTaxable(createPayrollItem.getIsTaxable());
    }
}
