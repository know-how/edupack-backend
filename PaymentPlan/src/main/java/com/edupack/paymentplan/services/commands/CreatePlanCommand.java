package com.edupack.paymentplan.services.commands;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreatePlanCommand(
        @NotBlank(message = "Account number is required")
        @Size(max = 64, message = "Account number must not exceed 64 characters")
        String accountNumber,
        @Size(max = 255, message = "Customer name must not exceed 255 characters")
        String customerName,
        @NotBlank(message = "Tariff code is required")
        @Size(max = 64, message = "Tariff code must not exceed 64 characters")
        String tariffCode,
        @NotNull(message = "Debt is required")
        @DecimalMin(value = "0.01", message = "Debt must be greater than zero")
        BigDecimal debt,
        @NotNull(message = "Repayment period is required")
        @Min(value = 1, message = "Repayment period must be greater than zero")
        Integer repaymentPeriod,
        LocalDate startDate,
        @DecimalMin(value = "0.0", message = "Deposit must not be negative")
        BigDecimal deposit) {
}
