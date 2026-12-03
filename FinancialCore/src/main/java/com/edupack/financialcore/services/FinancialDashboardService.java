package com.edupack.financialcore.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Read-only aggregates powering the Finance dashboard (metrics, recent
 * journal activity and ledger account-type breakdown). All queries are
 * scalar projections — no entity graph is serialized.
 */
public interface FinancialDashboardService {

    /** Headline KPIs for the Finance landing screen. */
    record DashboardMetrics(
            long journalCount,
            long ledgerAccountCount,
            long costCenterCount,
            long openFiscalYearCount,
            long closedFiscalYearCount,
            BigDecimal totalDebits,
            BigDecimal totalCredits,
            BigDecimal netLedgerBalance,
            String currentOpenYear,
            boolean postingAvailable) {

        public boolean balanced() {
            return totalDebits != null && totalDebits.compareTo(totalCredits) == 0;
        }
    }

    /** One row of recent journal activity (scalar projection only). */
    record ActivityItem(
            long id,
            String entryNumber,
            String description,
            String status,
            String entryDate,
            String timeAgo) {
    }

    /** Ledger accounts grouped by account type, with count and summed balance. */
    record AccountTypeBreakdown(String accountType, long accountCount, BigDecimal totalBalance) {
    }

    DashboardMetrics metrics();

    List<ActivityItem> activity();

    List<AccountTypeBreakdown> accountTypeBreakdown();

    /** Lightweight structure for the chart: label -> balance per account type. */
    Map<String, BigDecimal> balancesByAccountType();
}
