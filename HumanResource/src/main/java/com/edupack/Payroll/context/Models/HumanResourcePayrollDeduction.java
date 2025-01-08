package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.services.commands.CreatePayrollDeduction;
import com.edupack.commons.jpa.BaseEntity;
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
public class HumanResourcePayrollDeduction extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Double percentage;

    public static HumanResourcePayrollDeduction fromCommand(CreatePayrollDeduction createPayrollDeduction){
        if (createPayrollDeduction == null){
            return null;
        }
        HumanResourcePayrollDeduction humanResourcePayrollDeduction = new HumanResourcePayrollDeduction();
        humanResourcePayrollDeduction.update(createPayrollDeduction);
        return humanResourcePayrollDeduction;
    }

    public void update(CreatePayrollDeduction updateDeductions){
        this.setName(updateDeductions.getName());
        this.setPercentage(updateDeductions.getPercentage());
    }
}
