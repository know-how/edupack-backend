package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceDesignation;
import com.edupack.Hr.context.Models.HumanResourceEmployeeGrade;
import com.edupack.Payroll.context.services.commands.CreatePayGrade;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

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
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private HumanResourceEmployeeGrade payGradeName;

    private Double minimumSalary;

    private Double maximumSalary;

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
