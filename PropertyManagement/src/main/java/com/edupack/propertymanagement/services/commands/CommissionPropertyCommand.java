package com.edupack.propertymanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CommissionPropertyCommand(
        LocalDate commissionDate,
        LocalDate inServiceDate,
        Integer usefulLifeMonths,
        BigDecimal residualValue,
        String depreciationMethod,
        Long fiscalYearId) {
}
