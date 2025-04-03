package com.edupack.Payroll.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.commands
 * @DATE : 01/22/2025
 */
@Data
public class CreateDeductionType {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Deduction Name should be provided")
    private String deductionName;

    private String description;

    private Boolean isTaxable;
}
