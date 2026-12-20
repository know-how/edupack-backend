package com.edupack.assetmanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Command used by the Fleet Management module to capitalise/register a
 * vehicle in the fixed-asset register (single asset master).
 */
public record RegisterFleetAssetCommand(
        String registrationNumber,
        String make,
        String model,
        String condition,
        BigDecimal acquisitionCost,
        LocalDate acquisitionDate,
        Long campusId,
        Long locationId,
        Long costCenterId,
        Long departmentId,
        String fundSource,
        String custodian,
        Integer usefulLifeMonths,
        BigDecimal residualValue,
        String depreciationMethod,
        Boolean capitalize,
        Long budgetId,
        String creditAccountNumber,
        Long fiscalYearId,
        String notes) {
}
