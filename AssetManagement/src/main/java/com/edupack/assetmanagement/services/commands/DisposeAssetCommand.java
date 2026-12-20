package com.edupack.assetmanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DisposeAssetCommand(
        LocalDate dateDisposed,
        String disposalType,
        String reason,
        String disposer,
        String permissionPath,
        BigDecimal saleProceeds,
        String buyer,
        String proceedsAccountNumber,
        Long fiscalYearId) {
}
