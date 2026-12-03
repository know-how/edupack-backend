package com.edupack.Payroll.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services.commands
 * @Date 25/09/2023
 */
@Data
public class CreatePayrollDeduction {
    @JsonIgnore
    private Long id;

    @JsonIgnore
    private Long employeeId; // Changed to Long

//    private Long deductionType; // Changed to Long
    private Long componentId; // Changed to Long

    private LocalDate startDate;

    private LocalDate endDate;

    @NotNull(message = "Amount should be provided")
    private BigDecimal amount;

    private Boolean isRecurring;
}
