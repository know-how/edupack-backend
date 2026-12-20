package com.edupack.propertymanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreatePropertyCommand(
        String accountNumber,
        String ownershipType,
        String meterStatus,
        String propertyType,
        Long campusId,
        Long locationId,
        Long costCenterId,
        Long departmentId,
        String fundSource,
        BigDecimal acquisitionCost,
        LocalDate acquisitionDate,
        Integer usefulLifeMonths,
        BigDecimal residualValue,
        String depreciationMethod,
        Boolean underConstruction,
        Boolean capitalize,
        Long budgetId,
        String creditAccountNumber,
        Long fiscalYearId,
        String custodian) {
}
