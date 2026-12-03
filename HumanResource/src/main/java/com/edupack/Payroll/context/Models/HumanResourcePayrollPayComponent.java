package com.edupack.Payroll.context.Models;

import com.edupack.Payroll.context.Models.enums.CalculationType;
import com.edupack.Payroll.context.Models.enums.PayComponentType;
import com.edupack.Payroll.context.services.commands.CreatePayComponent;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author : Knowledge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Models
 * @DATE : 01/24/2025
 *
 * This entity represents a reusable template for any payroll component (e.g., earnings, deductions, taxes).
 * It acts as the core "rule" that defines how a payroll item is calculated.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class HumanResourcePayrollPayComponent extends BaseEntity implements Serializable {

    // The name of the pay component (e.g., "Base Salary", "Overtime", "Federal Income Tax", "401k Deduction")
    private String name;

    // The type of the component (e.g., "Earning", "Deduction", "Contribution", "Tax")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PayComponentType componentType; // Changed from String to the Enum

    // Make the system-identifier field distinct from the user-facing name
    @Enumerated(EnumType.STRING)
    private PayComponentType systemIdentifier; // This is the new, crucial field

    private String description;

    // Indicates if this component is applied on every payroll run
    private Boolean isRecurring;

    // The base value for calculation (e.g., a flat amount, a percentage, a multiplier)
    @Column(precision = 19, scale = 4)
    private BigDecimal calculationValue;

    private Boolean isActive;

    @Enumerated(EnumType.STRING) // Store the enum name in the database
    private CalculationType calculationType;

    // --- ADD THIS FIELD ---
    // Distinguishes deductions that reduce taxable income.
    // True for 401k, false for loan repayments. Not applicable to earnings.
    private Boolean isPreTax;

    // The order in which components are processed (e.g., 100 for Earnings, 200 for Pre-Tax Deductions, 300 for Taxes)
    private Integer processingOrder;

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
        this.setProcessingOrder(createPayComponent.getProcessingOrder());
        this.setComponentType(createPayComponent.getComponentType());
        this.setDescription(createPayComponent.getDescription());
        this.setIsRecurring(createPayComponent.getIsRecurring());
        this.setCalculationType(createPayComponent.getCalculationType());
        this.setCalculationValue(createPayComponent.getCalculationValue());
        this.setIsActive(createPayComponent.getIsActive());
    }
}