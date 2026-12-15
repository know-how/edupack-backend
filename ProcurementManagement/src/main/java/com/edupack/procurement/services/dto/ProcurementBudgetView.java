package com.edupack.procurement.services.dto;

import java.math.BigDecimal;

public record ProcurementBudgetView(
        Long id,
        String name,
        Long fiscalYearId,
        Long departmentId,
        Long costCenterId,
        String accountNumber,
        BigDecimal budgetAmount,
        BigDecimal consumedAmount,
        BigDecimal availableAmount,
        String currency,
        String status,
        String budgetType) {
}
