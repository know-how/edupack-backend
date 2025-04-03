package com.edupack.Payroll.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.commands
 * @DATE : 01/22/2025
 */
@Data
public class CreatePayRate {
    @JsonIgnore
    private Long id;

    private Long employeeId; // Changed to Long

    private Long payPeriodId; // Changed to Long

    private LocalDate effectiveDate;

    @NotBlank(message = "Pay Rate should be provided")
    private Double payRate;

    private String payType;

    private String currency;

    private Boolean isActive;
}
