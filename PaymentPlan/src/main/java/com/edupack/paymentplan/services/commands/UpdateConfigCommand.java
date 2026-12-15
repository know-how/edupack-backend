package com.edupack.paymentplan.services.commands;

import jakarta.validation.constraints.Min;

public record UpdateConfigCommand(
        @Min(value = 1, message = "Number of plans must be greater than zero")
        Integer numberOfPlans,
        @Min(value = 0, message = "First notice days must not be negative")
        Integer firstNoticeDays,
        @Min(value = 0, message = "Second notice days must not be negative")
        Integer secondNoticeDays,
        @Min(value = 0, message = "Summon days must not be negative")
        Integer summonDays) {
}
