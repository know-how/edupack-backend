package com.edupack.procurement.services;

import com.edupack.financialcore.Model.FinanceBudgetAllocation;
import com.edupack.procurement.services.dto.ProcurementBudgetView;

import java.util.List;

public interface BudgetService {

    List<ProcurementBudgetView> listBudgets();

    List<FinanceBudgetAllocation> listAllocations(Long budgetId);
}
