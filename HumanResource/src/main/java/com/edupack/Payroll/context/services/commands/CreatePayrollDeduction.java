package com.edupack.Payroll.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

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

    @NotBlank(message = "Deduction name should be provided")
    private String name;

    @NotBlank(message = "Deduction percentage should be provide")
    private Double percentage;

}
