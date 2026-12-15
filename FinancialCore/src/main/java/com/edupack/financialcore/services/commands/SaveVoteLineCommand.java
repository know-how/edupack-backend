package com.edupack.financialcore.services.commands;

import java.math.BigDecimal;

public record SaveVoteLineCommand(
        String voteCode,
        String description,
        Long costCenterId,
        Long fiscalYearId,
        String accountNumber,
        String chartVoteCode,
        String programme,
        String subProgramme,
        String category,
        String subCategory,
        BigDecimal budgetAmount,
        String status,
        String notes) {
}
