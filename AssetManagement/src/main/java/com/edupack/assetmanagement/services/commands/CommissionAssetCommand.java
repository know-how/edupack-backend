package com.edupack.assetmanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CommissionAssetCommand(
        LocalDate commissionDate,
        LocalDate inServiceDate,
        Integer usefulLifeMonths,
        BigDecimal residualValue,
        String depreciationMethod,
        Long fiscalYearId) {
}
