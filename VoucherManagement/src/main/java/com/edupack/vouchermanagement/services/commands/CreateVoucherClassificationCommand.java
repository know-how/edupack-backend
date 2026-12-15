package com.edupack.vouchermanagement.services.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateVoucherClassificationCommand(
        @NotBlank(message = "Classification title is required")
        @Size(max = 120, message = "Classification title must not exceed 120 characters")
        String title,
        @Size(max = 32, message = "Status must not exceed 32 characters")
        String status) {
}
