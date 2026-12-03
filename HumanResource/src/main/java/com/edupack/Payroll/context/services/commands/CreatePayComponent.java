package com.edupack.Payroll.context.services.commands;

import com.edupack.Payroll.context.Models.enums.CalculationType;
import com.edupack.Payroll.context.Models.enums.PayComponentType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.commands
 * @DATE : 01/22/2025
 */
@Data
public class CreatePayComponent {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Pay Component Name should be provided")
    private String name;

    @Enumerated(EnumType.STRING)
    private PayComponentType componentType;

    private String description;

    private Boolean isRecurring;

    @Enumerated(EnumType.STRING) // Store the enum name in the database
    private CalculationType calculationType;

    private BigDecimal calculationValue;

    private Boolean isActive;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Integer processingOrder;
}
