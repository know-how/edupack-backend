package com.edupack.Payroll.context.services.commands;

import com.edupack.Payroll.context.Models.enums.PayRateType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

    private Long payPeriodId; // Changed to Long

    private LocalDate effectiveDate;

    @NotBlank(message = "Pay Rate should be provided")
    private Double payRate;

    @Enumerated(EnumType.STRING)
    private PayRateType payType;

    private String currency;

    private Boolean isActive;
}
