package com.edupack.financialcore.services.serviceImpl;

import com.edupack.financialcore.Model.FiscalYear;
import com.edupack.financialcore.Model.JournalEntry;
import com.edupack.financialcore.Repositories.CostCenterRepository;
import com.edupack.financialcore.Repositories.FiscalYearRepository;
import com.edupack.financialcore.Repositories.JournalEntryRepository;
import com.edupack.financialcore.Repositories.LedgerAccountRepository;
import com.edupack.financialcore.services.FinancialDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinancialDashboardServiceImpl implements FinancialDashboardService {

    private static final String STATUS_POSTED = "POSTED";
    private static final String STATUS_OPEN = "OPEN";
    private static final String STATUS_CLOSED = "CLOSED";
    private static final int ACTIVITY_LIMIT = 10;

    private final JournalEntryRepository journalEntryRepository;
    private final LedgerAccountRepository ledgerAccountRepository;
    private final CostCenterRepository costCenterRepository;
    private final FiscalYearRepository fiscalYearRepository;

    @Override
    public DashboardMetrics metrics() {
        long journalCount = journalEntryRepository.countByStatus(STATUS_POSTED);
        long ledgerAccountCount = ledgerAccountRepository.count();
        long costCenterCount = costCenterRepository.count();
        long openFiscalYearCount = fiscalYearRepository.countByStatus(STATUS_OPEN);
        long closedFiscalYearCount = fiscalYearRepository.countByStatus(STATUS_CLOSED);

        BigDecimal totalDebits = journalEntryRepository.sumDebitsByStatus(STATUS_POSTED);
        BigDecimal totalCredits = journalEntryRepository.sumCreditsByStatus(STATUS_POSTED);
        BigDecimal netLedgerBalance = ledgerAccountRepository.sumCurrentBalances();

        FiscalYear openYear = fiscalYearRepository.findFirstByStatus(STATUS_OPEN).orElse(null);
        String currentOpenYear = openYear != null ? openYear.getYearName() : null;
        boolean postingAvailable = openYear != null;

        return new DashboardMetrics(
                journalCount,
                ledgerAccountCount,
                costCenterCount,
                openFiscalYearCount,
                closedFiscalYearCount,
                totalDebits,
                totalCredits,
                netLedgerBalance,
                currentOpenYear,
                postingAvailable);
    }

    @Override
    public List<ActivityItem> activity() {
        return journalEntryRepository.findTop10ByOrderByCreatedDateDesc().stream()
                .map(entry -> new ActivityItem(
                        entry.getId(),
                        entry.getEntryNumber(),
                        entry.getDescription(),
                        entry.getStatus(),
                        entry.getEntryDate() != null
                                ? entry.getEntryDate().format(DateTimeFormatter.ISO_LOCAL_DATE)
                                : "",
                        timeAgo(entry.getCreatedDate())))
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountTypeBreakdown> accountTypeBreakdown() {
        Map<String, Long> counts = ledgerAccountRepository.countGroupedByAccountType().stream()
                .collect(Collectors.toMap(row -> (String) row[0], row -> (Long) row[1]));
        Map<String, BigDecimal> balances = ledgerAccountRepository.sumBalancesGroupedByAccountType().stream()
                .collect(Collectors.toMap(row -> (String) row[0], row -> (BigDecimal) row[1]));

        // Stable, predictable order for the dashboard chart.
        List<String> order = List.of("ASSET", "LIABILITY", "EQUITY", "REVENUE", "EXPENSE");
        return order.stream()
                .filter(counts::containsKey)
                .map(type -> new AccountTypeBreakdown(
                        type,
                        counts.getOrDefault(type, 0L),
                        balances.getOrDefault(type, BigDecimal.ZERO)))
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, BigDecimal> balancesByAccountType() {
        Map<String, BigDecimal> balances = new LinkedHashMap<>();
        // Keep the chart stable and predictable: ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE
        for (String type : List.of("ASSET", "LIABILITY", "EQUITY", "REVENUE", "EXPENSE")) {
            balances.put(type, BigDecimal.ZERO);
        }
        ledgerAccountRepository.sumBalancesGroupedByAccountType()
                .forEach(row -> balances.put((String) row[0], (BigDecimal) row[1]));
        return balances;
    }

    private String timeAgo(Date date) {
        if (date == null) {
            return "";
        }
        long diffMs = System.currentTimeMillis() - date.getTime();
        if (diffMs < 0) {
            diffMs = 0;
        }
        long seconds = diffMs / 1000;
        if (seconds < 60) {
            return "just now";
        }
        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + " minute" + (minutes == 1 ? "" : "s") + " ago";
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return hours + " hour" + (hours == 1 ? "" : "s") + " ago";
        }
        long days = hours / 24;
        if (days < 7) {
            return days + " day" + (days == 1 ? "" : "s") + " ago";
        }
        long weeks = days / 7;
        if (weeks < 5) {
            return weeks + " week" + (weeks == 1 ? "" : "s") + " ago";
        }
        return new SimpleDateFormat("dd MMM yyyy").format(date);
    }
}
