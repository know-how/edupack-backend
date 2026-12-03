package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceDesignation;
import com.edupack.Hr.context.Models.HumanResourceEmployeeGrade;
import com.edupack.Payroll.context.services.commands.CreatePayGrade;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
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
public class HumanResourcePayrollPayGrade extends BaseEntity {


    @OneToOne
    private HumanResourceEmployeeGrade payGradeName;

    @Column(precision = 19, scale = 4)
    private BigDecimal minimumSalary;

    @Column(precision = 19, scale = 4)
    private BigDecimal maximumSalary;

    @OneToMany()
    private List<HumanResourceDesignation> designations;

    public static HumanResourcePayrollPayGrade fromCommand(CreatePayGrade createPayGrade){
        if (createPayGrade == null) {
            return null;
        }
        HumanResourcePayrollPayGrade payGrade = new HumanResourcePayrollPayGrade();
        payGrade.update(createPayGrade);
        return payGrade;
    }

    public void update(CreatePayGrade createPayGrade) {
        this.setMinimumSalary(createPayGrade.getMinimumSalary());
        this.setMaximumSalary(createPayGrade.getMaximumSalary());
    }
}
