package com.edupack.assetmanagement.services.commands;

public record AssetPostingProfileCommand(
        Long classificationId,
        String name,
        String assetAccountNumber,
        String cipAccountNumber,
        String accumulatedDepreciationAccountNumber,
        String depreciationExpenseAccountNumber,
        String maintenanceExpenseAccountNumber,
        String impairmentLossAccountNumber,
        String accumulatedImpairmentAccountNumber,
        String disposalGainAccountNumber,
        String disposalLossAccountNumber,
        String payableAccountNumber,
        String intercompanyReceivableAccountNumber,
        String intercompanyPayableAccountNumber) {
}
