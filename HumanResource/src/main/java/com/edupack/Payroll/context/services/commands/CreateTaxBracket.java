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
public class CreateTaxBracket {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Tax Type should be provided")
    private String taxType;

    @NotBlank(message = "Minimum Income should be provided")
    private Double minimumIncome;

    @NotBlank(message = "Maximum Income should be provided")
    private Double maximumIncome;

    @NotBlank(message = "Tax Rate should be provided")
    private Double taxRate;

}