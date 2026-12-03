package com.edupack.Payroll.context.services.commands;

import com.edupack.Payroll.context.Models.enums.PayRateType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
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

    @NotNull(message = "Pay Rate should be provided")
    private BigDecimal payRate;

    @Enumerated(EnumType.STRING)
    private PayRateType payType;

    private String currency;

    private Boolean isActive;
}
