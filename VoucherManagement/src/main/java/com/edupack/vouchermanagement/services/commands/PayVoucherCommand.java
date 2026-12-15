package com.edupack.vouchermanagement.services.commands;

import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PayVoucherCommand(
        BigDecimal amount,
        LocalDate paymentDate,
        @Size(max = 64, message = "Source account must not exceed 64 characters")
        String sourceAccount,
        @Size(max = 64, message = "Reference must not exceed 64 characters")
        String reference,
        @Size(max = 120, message = "Paid by must not exceed 120 characters")
        String paidBy) {
}
