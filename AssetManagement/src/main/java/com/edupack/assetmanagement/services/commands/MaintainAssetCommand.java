package com.edupack.assetmanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintainAssetCommand(
        String type,
        String notes,
        LocalDate dateMaintained,
        String maintainedBy,
        BigDecimal cost,
        String condition) {

    public MaintainAssetCommand(String type,
                                String notes,
                                LocalDate dateMaintained,
                                String maintainedBy,
                                BigDecimal cost) {
        this(type, notes, dateMaintained, maintainedBy, cost, null);
    }
}
