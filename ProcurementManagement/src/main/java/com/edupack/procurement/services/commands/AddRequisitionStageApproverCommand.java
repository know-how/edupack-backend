package com.edupack.procurement.services.commands;

import jakarta.validation.constraints.NotNull;

public record AddRequisitionStageApproverCommand(
        @NotNull(message = "Employee is required") Long employeeId
) {}
