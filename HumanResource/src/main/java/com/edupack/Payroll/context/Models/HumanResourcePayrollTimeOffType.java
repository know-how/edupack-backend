package com.edupack.Payroll.context.Models;

import com.edupack.Payroll.context.services.commands.CreateTimeOffType;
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
public class HumanResourcePayrollTimeOffType extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    public static HumanResourcePayrollTimeOffType fromCommand(CreateTimeOffType createTimeOffType){
        if (createTimeOffType == null){
            return null;
        }
        HumanResourcePayrollTimeOffType timeOffType = new HumanResourcePayrollTimeOffType();
        timeOffType.update(createTimeOffType);
        return timeOffType;
    }

    public void update(CreateTimeOffType createTimeOffType){
        this.setName(createTimeOffType.getName());
        this.setDescription(createTimeOffType.getDescription());
    }
}
