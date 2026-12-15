package com.edupack.paymentplan.services.commands;

import jakarta.validation.constraints.Size;

public record ReversePaymentCommand(
        @Size(max = 120, message = "Approved by must not exceed 120 characters")
        String approvedBy,
        @Size(max = 500, message = "Reason must not exceed 500 characters")
        String reason) {
}
