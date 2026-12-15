package com.edupack.paymentplan.services.commands;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EditPeriodCommand(
        @NotNull(message = "New repayment period is required")
        @Min(value = 1, message = "New repayment period must be greater than zero")
        Integer newPeriod) {
}
