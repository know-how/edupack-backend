package com.edupack.procurement.api;

import com.edupack.financialcore.Model.FinanceBudgetAllocation;
import com.edupack.procurement.services.BudgetService;
import com.edupack.procurement.services.dto.ProcurementBudgetView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Procurement")
@RequestMapping("/v1/procurement")
@RequiredArgsConstructor
public class ProcurementBudgetController {

    private final BudgetService budgetService;

    @GetMapping({"/budget/balances", "/budget/available"})
    @Operation(summary = "List procurement budget lines from the Financial module")
    public List<ProcurementBudgetView> listBudgets() {
        return budgetService.listBudgets();
    }

    @GetMapping("/budget/{id}/allocations")
    @Operation(summary = "List department allocations for a financial budget line")
    public List<FinanceBudgetAllocation> allocations(@PathVariable Long id) {
        return budgetService.listAllocations(id);
    }
}
