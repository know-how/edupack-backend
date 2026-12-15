package com.edupack.paymentplan.services.commands;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateTariffCommand(
        @NotBlank(message = "Tariff code is required")
        @Size(max = 64, message = "Tariff code must not exceed 64 characters")
        String tariffCode,
        @NotBlank(message = "Tariff name is required")
        @Size(max = 120, message = "Tariff name must not exceed 120 characters")
        String tariffName,
        @DecimalMin(value = "0.0", message = "Minimum amount must not be negative")
        BigDecimal minAmount,
        @Min(value = 1, message = "Maximum period must be greater than zero")
        Integer maxPeriod) {
}
