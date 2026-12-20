package com.edupack.assetmanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Command used by Property Management to register a property (land, building,
 * infrastructure or a building component) in the fixed-asset register.
 */
public record RegisterPropertyAssetCommand(
        String propertyAccountNumber,
        String propertyType,
        String assetName,
        LocalDate acquisitionDate,
        BigDecimal acquisitionCost,
        Long campusId,
        Long locationId,
        Long costCenterId,
        Long departmentId,
        String fundSource,
        String custodian,
        Integer usefulLifeMonths,
        BigDecimal residualValue,
        String depreciationMethod,
        Boolean underConstruction,
        Boolean capitalize,
        Long budgetId,
        String creditAccountNumber,
        Long fiscalYearId,
        Long parentAssetId,
        String notes) {
}
