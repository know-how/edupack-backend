package com.edupack.Payroll.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateTaxBracket {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Tax Type should be provided")
    private String taxType;

    @NotNull(message = "Minimum Income should be provided")
    private BigDecimal minimumIncome;

    @NotNull(message = "Maximum Income should be provided")
    private BigDecimal maximumIncome;

    @NotNull(message = "Tax Rate should be provided")
    private Double taxRate;

}