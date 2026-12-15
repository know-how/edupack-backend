package com.edupack.paymentplan.services.commands;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PayCommand(
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        BigDecimal amount,
        LocalDate datePaid,
        @NotBlank(message = "Receipt number is required")
        @Size(max = 64, message = "Receipt number must not exceed 64 characters")
        String receiptNumber,
        @Size(max = 64, message = "Purpose must not exceed 64 characters")
        String purpose) {
}
