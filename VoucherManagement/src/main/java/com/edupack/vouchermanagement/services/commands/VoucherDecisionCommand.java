package com.edupack.vouchermanagement.services.commands;

import jakarta.validation.constraints.Size;

public record VoucherDecisionCommand(
        @Size(max = 120, message = "Approver must not exceed 120 characters")
        String approver,
        @Size(max = 500, message = "Comment must not exceed 500 characters")
        String comment) {
}
