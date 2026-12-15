package com.edupack.procurement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateVariationCommand(
        BigDecimal amount,
        BigDecimal variance,
        LocalDate variationDate,
        String type,
        String notes,
        String requestedBy) {
}
