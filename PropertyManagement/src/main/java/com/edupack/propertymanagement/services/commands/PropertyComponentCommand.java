package com.edupack.propertymanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PropertyComponentCommand(
        String componentName,
        String componentType,
        BigDecimal acquisitionCost,
        LocalDate acquisitionDate,
        Integer usefulLifeMonths,
        BigDecimal residualValue,
        String depreciationMethod,
        Boolean capitalize,
        Long budgetId,
        String creditAccountNumber,
        Long fiscalYearId,
        String notes) {
}
