package com.edupack.procurement.services.commands;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateRequisitionStageCommand(
        @NotBlank(message = "Stage name is required")
        @Size(max = 120, message = "Stage name must not exceed 120 characters")
        String name,
        @NotNull(message = "Priority is required")
        @Min(value = 0, message = "Priority must not be negative")
        Integer priority
) {}
