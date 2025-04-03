package com.edupack.Payroll.context.Models;

import com.edupack.Payroll.context.services.commands.CreateContributionType;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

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
public class HumanResourcePayrollContributionType extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String contributionName;

    private String description;

    public static HumanResourcePayrollContributionType fromCommand(CreateContributionType createContributionType){
        if(createContributionType == null){
            return null;
        }
        HumanResourcePayrollContributionType contributionType = new HumanResourcePayrollContributionType();
        contributionType.update(createContributionType);
        return contributionType;
    }

    public void update(CreateContributionType createContributionType) {
        this.setContributionName(createContributionType.getContributionName());
        this.setDescription(createContributionType.getDescription());
    }
}
