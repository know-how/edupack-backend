package com.edupack.Payroll.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.services.commands.CreateContribution;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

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
public class HumanResourcePayrollContribution extends BaseEntity {


    @ManyToOne
    @JoinColumn(name = "employee_id")
    private HumanResourceEmployee employee;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pay_component_id")
    private HumanResourcePayrollPayComponent payComponent;

//    @ManyToOne
//    @JoinColumn(name = "contribution_type_id")
//    private HumanResourcePayrollContributionType contributionType;

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(precision = 19, scale = 4)
    private BigDecimal employeeAmount;

    @Column(precision = 19, scale = 4)
    private BigDecimal companyAmount;
    private Boolean isRecurring;

    public static HumanResourcePayrollContribution fromCommand(CreateContribution createContribution){
        if (createContribution == null){
            return null;
        }
        HumanResourcePayrollContribution contribution = new HumanResourcePayrollContribution();
        contribution.update(createContribution);
        return contribution;
    }

    public void update(CreateContribution createContribution) {
        this.setStartDate(createContribution.getStartDate());
        this.setEndDate(createContribution.getEndDate());
        this.setEmployeeAmount(createContribution.getEmployeeAmount());
        this.setCompanyAmount(createContribution.getCompanyAmount());
        this.setIsRecurring(createContribution.getIsRecurring());
    }
}
