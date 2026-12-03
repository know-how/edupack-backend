package com.edupack.Payroll.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.commands
 * @DATE : 01/22/2025
 */
@Data
public class CreatePayGrade {

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Pay Grade Name should be provided")

    private Long payGradeName;

    private BigDecimal minimumSalary;

    private BigDecimal maximumSalary;
}
