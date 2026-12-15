package com.edupack.financialcore.services.dto;

import java.math.BigDecimal;

/**
 * Department budget roll-up derived from its cost centres' vote lines
 * (budget lines): department -> cost centres -> vote lines -> posted/committed
 * ledger amounts.
 */
public record DepartmentBudgetView(
        Long departmentId,
        String departmentCode,
        String departmentName,
        Long fiscalYearId,
        String fiscalYearName,
        long costCenterCount,
        long voteLineCount,
        BigDecimal budgetedAmount,
        BigDecimal committedAmount,
        BigDecimal actualAmount,
        BigDecimal availableAmount) {
}
