package com.edupack.Payroll.context.services.commands;

import com.edupack.enums.PayrollStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services.commands
 * @Date 25/09/2023
 */
@Data
public class CreatePayroll {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Payroll status should be provided")
    private PayrollStatus status;

    @NotBlank(message = "Employee base salary should be provided")
    private Long baseSalary;

    @NotBlank(message = "Employee should be provided")
    private Long employee;

    @NotBlank(message = "Salary should be provided")
    private Double netSalary;

    private List<Long> earnings;

    private List<Long> deductions;
}
