package com.edupack.assetmanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintainAssetCommand(
        String type,
        String notes,
        LocalDate dateMaintained,
        String maintainedBy,
        BigDecimal cost,
        String condition,
        Boolean capitalize,
        Long budgetId,
        String creditAccountNumber,
        Long fiscalYearId) {

    public MaintainAssetCommand(String type,
                                String notes,
                                LocalDate dateMaintained,
                                String maintainedBy,
                                BigDecimal cost,
                                String condition) {
        this(type, notes, dateMaintained, maintainedBy, cost, condition, null, null, null, null);
    }
}
