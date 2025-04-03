package com.edupack.Payroll.context.Models;

import com.edupack.Payroll.context.services.commands.CreatePayComponent;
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
public class HumanResourcePayrollPayComponent extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String componentType;
    private String description;
    private Boolean isRecurring;
    private String calculationType;
    private Double calculationValue;
    private Boolean isActive;

    public static HumanResourcePayrollPayComponent fromCommand(CreatePayComponent createPayComponent){
        if (createPayComponent == null){
            return null;
        }
        HumanResourcePayrollPayComponent payComponent = new HumanResourcePayrollPayComponent();
        payComponent.update(createPayComponent);
        return payComponent;
    }

    public void update(CreatePayComponent createPayComponent) {
        this.setName(createPayComponent.getName());
        this.setComponentType(createPayComponent.getComponentType());
        this.setDescription(createPayComponent.getDescription());
        this.setIsRecurring(createPayComponent.getIsRecurring());
        this.setCalculationType(createPayComponent.getCalculationType());
        this.setCalculationValue(createPayComponent.getCalculationValue());
        this.setIsActive(createPayComponent.getIsActive());
    }
}
