package com.edupack.assetmanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ImpairAssetCommand(
        LocalDate impairmentDate,
        BigDecimal amount,
        String reason,
        Long fiscalYearId) {
}
