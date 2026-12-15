package com.edupack.procurement.services.commands;

import jakarta.validation.constraints.NotNull;

public record AddRfqStageApproverCommand(
        @NotNull(message = "Employee is required") Long employeeId
) {}
