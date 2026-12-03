package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.services.commands.CreatePayrollDeduction;
import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.math.BigDecimal;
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
public class HumanResourcePayrollDeduction extends BaseEntity {


    @ManyToOne
    @JoinColumn(name = "employee_id")
    private HumanResourceEmployee employee;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pay_component_id")
    private HumanResourcePayrollPayComponent payComponent;

//    @ManyToOne
//    @JoinColumn(name = "deduction_type_id")
//    private HumanResourcePayrollDeductionType deductionType;

    private LocalDate startDate;

    private LocalDate endDate;

    @Column(precision = 19, scale = 4)
    private BigDecimal amount;

    private Boolean isRecurring;

    public static HumanResourcePayrollDeduction fromCommand(CreatePayrollDeduction createDeduction){
        if(createDeduction == null){
            return null;
        }
        HumanResourcePayrollDeduction deduction = new HumanResourcePayrollDeduction();
        deduction.update(createDeduction);
        return deduction;
    }

    public void update(CreatePayrollDeduction createDeduction){
        this.setStartDate(createDeduction.getStartDate());
        this.setEndDate(createDeduction.getEndDate());
        this.setAmount(createDeduction.getAmount());
        this.setIsRecurring(createDeduction.getIsRecurring());
    }
}
