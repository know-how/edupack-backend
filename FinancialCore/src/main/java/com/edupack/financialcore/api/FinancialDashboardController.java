package com.edupack.financialcore.api;

import com.edupack.financialcore.services.FinancialDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Finance dashboard aggregates (FinancialCore). Mirrors the admissions
 * dashboard controller shape: /metrics, /activity, /account-types.
 */
@RestController
@Tag(name = "Financial Core — Dashboard")
@RequestMapping("/api/v1/financials/dashboard")
@RequiredArgsConstructor
public class FinancialDashboardController {

    private final FinancialDashboardService dashboardService;

    @GetMapping("/metrics")
    @Operation(summary = "Finance headline KPIs (journals, ledgers, fiscal years, balance)")
    public FinancialDashboardService.DashboardMetrics metrics() {
        return dashboardService.metrics();
    }

    @GetMapping("/activity")
    @Operation(summary = "Most recent journal entries (activity feed)")
    public List<FinancialDashboardService.ActivityItem> activity() {
        return dashboardService.activity();
    }

    @GetMapping("/account-types")
    @Operation(summary = "Ledger accounts grouped by account type with balances")
    public List<FinancialDashboardService.AccountTypeBreakdown> accountTypes() {
        return dashboardService.accountTypeBreakdown();
    }
}
