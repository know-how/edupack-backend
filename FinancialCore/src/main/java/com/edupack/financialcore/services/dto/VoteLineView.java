package com.edupack.financialcore.services.dto;

import java.math.BigDecimal;

public record VoteLineView(
        Long id,
        String voteCode,
        String description,
        Long costCenterId,
        String costCenterCode,
        String costCenterName,
        Long departmentId,
        String departmentName,
        Long fiscalYearId,
        String fiscalYearName,
        String accountNumber,
        String chartVoteCode,
        String programme,
        String subProgramme,
        String category,
        String subCategory,
        BigDecimal budgetAmount,
        BigDecimal creditTotal,
        BigDecimal debitTotal,
        BigDecimal pendingDebit,
        BigDecimal postedDebit,
        BigDecimal availableBalance,
        String status,
        String notes,
        boolean active,
        boolean deleted) {
}
