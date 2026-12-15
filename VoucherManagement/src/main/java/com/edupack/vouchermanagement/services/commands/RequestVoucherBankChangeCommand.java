package com.edupack.vouchermanagement.services.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestVoucherBankChangeCommand(
        @Size(max = 64, message = "Old account must not exceed 64 characters")
        String oldAccount,
        @NotBlank(message = "New account is required")
        @Size(max = 64, message = "New account must not exceed 64 characters")
        String newAccount,
        @Size(max = 120, message = "Requested by must not exceed 120 characters")
        String requestedBy,
        @Size(max = 500, message = "Notes must not exceed 500 characters")
        String notes) {
}
