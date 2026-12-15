package com.edupack.procurement.services.serviceImpl;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.FinanceBudget;
import com.edupack.financialcore.Model.FinanceBudgetAllocation;
import com.edupack.financialcore.Repositories.FinanceBudgetAllocationRepository;
import com.edupack.financialcore.Repositories.FinanceBudgetRepository;
import com.edupack.procurement.services.BudgetService;
import com.edupack.procurement.services.dto.ProcurementBudgetView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Procurement budgets are created and maintained in the Financial module.
 * Procurement only consumes the budget lines for selection, calculations and
 * balance viewing against finance_budget / finance_budget_allocation.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BudgetServiceImpl implements BudgetService {

    private final FinanceBudgetRepository financeBudgetRepository;
    private final FinanceBudgetAllocationRepository allocationRepository;

    @Override
    public List<ProcurementBudgetView> listBudgets() {
        return financeBudgetRepository.findByDeletedFalseOrderByCreatedDateDesc()
                .stream()
                .filter(budget -> {
                    String type = budget.getBudgetType() == null ? "GENERAL" : budget.getBudgetType();
                    return "PROCUREMENT".equalsIgnoreCase(type) || "GENERAL".equalsIgnoreCase(type);
                })
                .map(this::toView)
                .toList();
    }

    @Override
    public List<FinanceBudgetAllocation> listAllocations(Long budgetId) {
        financeBudgetRepository.findByIdAndDeletedFalse(budgetId)
                .orElseThrow(() -> new RecordNotFoundException("Budget not found: " + budgetId));
        return allocationRepository.findByBudgetIdAndDeletedFalseOrderByUnitTypeAscUnitNameAsc(budgetId);
    }

    private ProcurementBudgetView toView(FinanceBudget budget) {
        BigDecimal amount = nonNull(budget.getBudgetAmount());
        BigDecimal consumed = nonNull(budget.getConsumedAmount());
        return new ProcurementBudgetView(
                budget.getId(),
                budget.getName(),
                budget.getFiscalYearId(),
                budget.getDepartmentId(),
                budget.getCostCenterId(),
                budget.getAccountNumber(),
                amount,
                consumed,
                amount.subtract(consumed),
                budget.getCurrency(),
                budget.getStatus(),
                budget.getBudgetType());
    }

    private BigDecimal nonNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
