package com.edupack.Payroll.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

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

    private String componentType;

    private String description;

    private Boolean isRecurring;

    private String calculationType;

    private Double calculationValue;

    private Boolean isActive;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
