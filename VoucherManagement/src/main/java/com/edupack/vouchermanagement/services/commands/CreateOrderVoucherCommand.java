package com.edupack.vouchermanagement.services.commands;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateOrderVoucherCommand(
        Long departmentId,
        LocalDate dateRequested,
        @Size(max = 500, message = "Description must not exceed 500 characters")
        String description,
        @Size(max = 120, message = "Initiator must not exceed 120 characters")
        String initiator,
        @Size(max = 32, message = "Type must not exceed 32 characters")
        String type,
        @Size(max = 255, message = "Beneficiary must not exceed 255 characters")
        String beneficiary,
        @Size(max = 64, message = "Beneficiary account must not exceed 64 characters")
        String beneficiaryAccount,
        @Size(max = 64, message = "Vote code must not exceed 64 characters")
        String voteCode,
        @Size(max = 8, message = "Budget query must not exceed 8 characters")
        String budgetQuery,
        @Size(max = 64, message = "Source account must not exceed 64 characters")
        String sourceAccount,
        @Size(max = 8, message = "Has tax must not exceed 8 characters")
        String hasTax,
        BigDecimal voucherAmount,
        @NotNull(message = "Order number is required")
        Long orderNo,
        @Size(max = 64, message = "Contract number must not exceed 64 characters")
        String contractNo,
        @Size(max = 64, message = "Invoice number must not exceed 64 characters")
        String invoiceNo,
        LocalDate deliveryDate,
        Long classificationId) {
}
