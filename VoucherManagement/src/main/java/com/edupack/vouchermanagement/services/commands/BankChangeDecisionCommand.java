package com.edupack.vouchermanagement.services.commands;

import jakarta.validation.constraints.Size;

public record BankChangeDecisionCommand(
        @Size(max = 120, message = "Approved by must not exceed 120 characters")
        String approvedBy) {
}
