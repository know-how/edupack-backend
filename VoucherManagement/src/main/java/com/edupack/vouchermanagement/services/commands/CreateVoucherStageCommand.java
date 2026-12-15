package com.edupack.vouchermanagement.services.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateVoucherStageCommand(
        @NotBlank(message = "Stage name is required")
        @Size(max = 120, message = "Stage name must not exceed 120 characters")
        String name,
        Integer priority,
        @Size(max = 16, message = "Allocation must not exceed 16 characters")
        String allocation) {
}
