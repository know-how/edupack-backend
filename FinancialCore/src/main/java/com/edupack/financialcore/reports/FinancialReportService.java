package com.edupack.financialcore.reports;

import com.edupack.financialcore.reports.FinancialReport.Row;
import com.edupack.financialcore.reports.FinancialReport.Section;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class FinancialReportService {

    private final JdbcTemplate jdbc;

    public FinancialReportService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public FinancialReport accountLedger(String accountNumber, Long fiscalYearId, Long periodId,
                                         Long campusId, String currency) {
        String accountName = accountNumber == null ? null : jdbc.query(
                "select account_name from ledger_account where account_number = ? order by id desc limit 1",
                rs -> rs.next() ? rs.getString(1) : null, accountNumber);

        List<Row> rows = rawLines(fiscalYearId, periodId, campusId, currency, null, accountNumber);
        BigDecimal running = BigDecimal.ZERO;
        List<Row> withBalance = new ArrayList<>();
        for (Row row : rows) {
            running = running.add(row.debit().subtract(row.credit()));
            withBalance.add(new Row(row.reference(), row.description(), row.date(), row.status(),
                    row.accountType(), row.debit(), row.credit(), running));
        }
        BigDecimal debit = rows.stream().map(Row::debit).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal credit = rows.stream().map(Row::credit).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        totals.put("debits", debit);
        totals.put("credits", credit);
        totals.put("closingBalance", running);

        String label = (accountNumber == null ? "All accounts" : accountNumber + " · " + (accountName == null ? "Account" : accountName));
        return new FinancialReport("ledger", "Account Ledger", List.of(new Section(label, withBalance)),
                totals, true, List.of());
    }

    public FinancialReport trialBalance(Long fiscalYearId, Long periodId, Long campusId, String currency) {
        Long year = fiscalYearId == null ? activeYear() : fiscalYearId;
        StringBuilder sql = new StringBuilder("""
                select la.account_number, la.account_name, la.account_type, la.normal_balance,
                       coalesce(sum(jel.debit_amount), 0) as debit_total,
                       coalesce(sum(jel.credit_amount), 0) as credit_total
                from ledger_account la
                left join journal_entry_line jel on jel.ledger_account_id = la.id
                left join journal_entry je on je.id = jel.journal_entry_id and je.status = 'POSTED'
                where la.deleted = false
                """);
        List<Object> args = new ArrayList<>();
        if (year != null) {
            sql.append(" and la.fiscal_year_id = ?");
            args.add(year);
        }
        if (periodId != null) {
            sql.append(" and je.fiscal_period_id = ?");
            args.add(periodId);
        }
        if (campusId != null) {
            sql.append(" and jel.campus_id = ?");
            args.add(campusId);
        }
        if (currency != null && !currency.isBlank()) {
            sql.append(" and jel.currency = ?");
            args.add(currency.toUpperCase());
        }
        sql.append(" group by la.account_number, la.account_name, la.account_type, la.normal_balance ");
        sql.append(" order by la.account_number");

        List<Row> rows = new ArrayList<>();
        BigDecimal debitTotal = BigDecimal.ZERO;
        BigDecimal creditTotal = BigDecimal.ZERO;
        for (Map<String, Object> row : jdbc.queryForList(sql.toString(), args.toArray())) {
            BigDecimal debit = money(row.get("debit_total"));
            BigDecimal credit = money(row.get("credit_total"));
            BigDecimal net = debit.subtract(credit);
            BigDecimal debitBalance = net.signum() > 0 ? net : BigDecimal.ZERO;
            BigDecimal creditBalance = net.signum() < 0 ? net.negate() : BigDecimal.ZERO;
            debitTotal = debitTotal.add(debitBalance);
            creditTotal = creditTotal.add(creditBalance);
            rows.add(new Row(
                    String.valueOf(row.get("account_number")),
                    String.valueOf(row.get("account_name")),
                    "",
                    debitBalance.signum() >= 0 ? "DEBIT" : "CREDIT",
                    String.valueOf(row.get("account_type")),
                    debitBalance,
                    creditBalance,
                    net));
        }
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        totals.put("debitBalance", debitTotal);
        totals.put("creditBalance", creditTotal);
        boolean balanced = debitTotal.compareTo(creditTotal) == 0;
        return new FinancialReport("trial-balance", "Trial Balance",
                List.of(new Section("Accounts", rows)), totals, balanced,
                balanced ? List.of() : List.of("Trial balance is out of balance."));
    }

    public FinancialReport cashbook(Long fiscalYearId, Long periodId, Long campusId, String currency) {
        List<Row> lines = rawLines(fiscalYearId, periodId, campusId, currency,
                "and (la.account_number like '11%' or lower(la.account_name) like '%cash%' or lower(la.account_name) like '%bank%')",
                null);
        Map<String, List<Row>> grouped = new LinkedHashMap<>();
        for (Row row : lines) {
            grouped.computeIfAbsent(row.reference(), key -> new ArrayList<>()).add(row);
        }
        List<Section> sections = new ArrayList<>();
        for (Map.Entry<String, List<Row>> entry : grouped.entrySet()) {
            BigDecimal running = BigDecimal.ZERO;
            List<Row> balancedRows = new ArrayList<>();
            for (Row row : entry.getValue()) {
                running = running.add(row.debit().subtract(row.credit()));
                balancedRows.add(new Row(row.reference(), row.description(), row.date(), row.status(),
                        row.accountType(), row.debit(), row.credit(), running));
            }
            sections.add(new Section(entry.getKey(), balancedRows));
        }
        BigDecimal debit = lines.stream().map(Row::debit).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal credit = lines.stream().map(Row::credit).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        totals.put("receipts", debit);
        totals.put("payments", credit);
        totals.put("net", debit.subtract(credit));
        return new FinancialReport("cashbook", "Cashbook", sections, totals, true, List.of());
    }

    public FinancialReport journalRegister(Long fiscalYearId, Long periodId, Long campusId, String currency) {
        StringBuilder sql = new StringBuilder("""
                select je.entry_number, je.description, je.entry_date, je.status,
                       coalesce(sum(jel.debit_amount), 0) as debit_total,
                       coalesce(sum(jel.credit_amount), 0) as credit_total
                from journal_entry je
                left join journal_entry_line jel on jel.journal_entry_id = je.id
                where je.deleted = false
                """);
        List<Object> args = new ArrayList<>();
        if (fiscalYearId != null) { sql.append(" and je.fiscal_year_id = ?"); args.add(fiscalYearId); }
        if (periodId != null) { sql.append(" and je.fiscal_period_id = ?"); args.add(periodId); }
        if (currency != null && !currency.isBlank()) { sql.append(" and jel.currency = ?"); args.add(currency.toUpperCase()); }
        sql.append(" group by je.id, je.entry_number, je.description, je.entry_date, je.status order by je.entry_date desc, je.id desc");
        List<Row> rows = jdbc.queryForList(sql.toString(), args.toArray()).stream()
                .map(row -> new Row(
                        String.valueOf(row.get("entry_number")),
                        String.valueOf(row.get("description")),
                        row.get("entry_date") == null ? "" : String.valueOf(row.get("entry_date")),
                        String.valueOf(row.get("status")),
                        "",
                        money(row.get("debit_total")),
                        money(row.get("credit_total")),
                        money(row.get("debit_total")).subtract(money(row.get("credit_total")))))
                .collect(Collectors.toList());
        BigDecimal debit = rows.stream().map(Row::debit).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal credit = rows.stream().map(Row::credit).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        totals.put("debits", debit);
        totals.put("credits", credit);
        return new FinancialReport("journal-register", "Journal Register",
                List.of(new Section("Entries", rows)), totals, debit.compareTo(credit) == 0, List.of());
    }

    public FinancialReport incomeStatement(Long fiscalYearId, Long periodId, Long campusId, String currency) {
        List<Row> rows = rawLines(fiscalYearId, periodId, campusId, currency,
                "and la.account_type in ('REVENUE', 'INCOME', 'EXPENSE')", null);
        Map<String, Row> grouped = new LinkedHashMap<>();
        for (Row row : rows) {
            grouped.merge(row.reference(), row, (first, second) -> new Row(first.reference(), first.description(),
                    first.date(), first.status(), first.accountType(),
                    first.debit().add(second.debit()), first.credit().add(second.credit()), BigDecimal.ZERO));
        }
        List<Row> income = new ArrayList<>();
        List<Row> expenses = new ArrayList<>();
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        for (Row row : grouped.values()) {
            boolean isIncome = "REVENUE".equals(row.accountType()) || "INCOME".equals(row.accountType());
            BigDecimal amount = isIncome ? row.credit().subtract(row.debit()) : row.debit().subtract(row.credit());
            Row display = new Row(row.reference(), row.description(), "", "", row.accountType(),
                    row.debit(), row.credit(), amount);
            if (isIncome) {
                income.add(display);
                totalIncome = totalIncome.add(amount);
            } else {
                expenses.add(display);
                totalExpense = totalExpense.add(amount);
            }
        }
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        totals.put("income", totalIncome);
        totals.put("expenses", totalExpense);
        totals.put("surplus", totalIncome.subtract(totalExpense));
        return new FinancialReport("income-statement", "Income Statement",
                List.of(new Section("Income", income), new Section("Expenditure", expenses)),
                totals, true, List.of());
    }

    public FinancialReport balanceSheet(Long fiscalYearId, Long periodId, Long campusId, String currency) {
        List<Row> rows = rawLines(fiscalYearId, periodId, campusId, currency,
                "and la.account_type in ('ASSET', 'LIABILITY', 'EQUITY', 'REVENUE', 'INCOME', 'EXPENSE')", null);
        Map<String, Row> grouped = new LinkedHashMap<>();
        for (Row row : rows) {
            grouped.merge(row.reference(), row, (first, second) -> new Row(first.reference(), first.description(),
                    first.date(), first.status(), first.accountType(),
                    first.debit().add(second.debit()), first.credit().add(second.credit()), BigDecimal.ZERO));
        }
        List<Row> assets = new ArrayList<>();
        List<Row> liabilities = new ArrayList<>();
        List<Row> equity = new ArrayList<>();
        BigDecimal totalAssets = BigDecimal.ZERO;
        BigDecimal totalLiabilities = BigDecimal.ZERO;
        BigDecimal totalEquity = BigDecimal.ZERO;
        BigDecimal surplus = BigDecimal.ZERO;
        for (Row row : grouped.values()) {
            BigDecimal net = row.debit().subtract(row.credit());
            Row display = new Row(row.reference(), row.description(), "", "", row.accountType(),
                    row.debit(), row.credit(), net.abs());
            switch (row.accountType()) {
                case "ASSET" -> { assets.add(display); totalAssets = totalAssets.add(net); }
                case "LIABILITY" -> { liabilities.add(display); totalLiabilities = totalLiabilities.add(net.negate()); }
                case "EQUITY" -> { equity.add(display); totalEquity = totalEquity.add(net.negate()); }
                case "REVENUE", "INCOME" -> surplus = surplus.add(net.negate());
                case "EXPENSE" -> surplus = surplus.subtract(net);
                default -> { }
            }
        }
        equity.add(new Row("SURPLUS", "Current period surplus", "", "", "EQUITY",
                BigDecimal.ZERO, BigDecimal.ZERO, surplus));
        totalEquity = totalEquity.add(surplus);
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        totals.put("assets", totalAssets);
        totals.put("liabilities", totalLiabilities);
        totals.put("equity", totalEquity);
        totals.put("liabilitiesAndEquity", totalLiabilities.add(totalEquity));
        boolean balanced = totalAssets.compareTo(totalLiabilities.add(totalEquity)) == 0;
        return new FinancialReport("balance-sheet", "Balance Sheet",
                List.of(new Section("Assets", assets), new Section("Liabilities", liabilities),
                        new Section("Equity", equity)), totals, balanced,
                balanced ? List.of() : List.of("Assets do not equal liabilities plus equity."));
    }

    public FinancialReport cashFlow(Long fiscalYearId, Long periodId, Long campusId, String currency) {
        List<Row> lines = rawLines(fiscalYearId, periodId, campusId, currency,
                "and (la.account_number like '11%' or lower(la.account_name) like '%cash%' or lower(la.account_name) like '%bank%')",
                null);
        BigDecimal inflows = lines.stream().map(Row::debit).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal outflows = lines.stream().map(Row::credit).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal net = inflows.subtract(outflows);
        List<Row> operating = List.of(
                new Row("OPERATING", "Operating inflows", "", "", "", inflows, BigDecimal.ZERO, inflows),
                new Row("OPERATING", "Operating outflows", "", "", "", BigDecimal.ZERO, outflows, outflows.negate()),
                new Row("OPERATING", "Net cash from operations", "", "", "", BigDecimal.ZERO, BigDecimal.ZERO, net)
        );
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        totals.put("operating", net);
        totals.put("investing", BigDecimal.ZERO);
        totals.put("financing", BigDecimal.ZERO);
        totals.put("netChange", net);
        return new FinancialReport("cash-flow", "Cash Flow Statement",
                List.of(new Section("Operating activities", operating),
                        new Section("Investing activities", List.of()),
                        new Section("Financing activities", List.of())),
                totals, true, List.of("Cash flow is presented from posted cash and bank ledger movements."));
    }

    private List<Row> rawLines(Long fiscalYearId, Long periodId, Long campusId, String currency,
                               String extraWhere, String accountNumber) {
        StringBuilder sql = new StringBuilder("""
                select la.account_number, la.account_name, la.account_type, la.normal_balance,
                       je.entry_number, je.entry_date, je.description, je.status,
                       jel.debit_amount, jel.credit_amount
                from journal_entry_line jel
                join journal_entry je on je.id = jel.journal_entry_id
                join ledger_account la on la.id = jel.ledger_account_id
                where je.status = 'POSTED' and je.deleted = false
                """);
        List<Object> args = new ArrayList<>();
        if (fiscalYearId != null) { sql.append(" and je.fiscal_year_id = ?"); args.add(fiscalYearId); }
        if (periodId != null) { sql.append(" and je.fiscal_period_id = ?"); args.add(periodId); }
        if (campusId != null) { sql.append(" and jel.campus_id = ?"); args.add(campusId); }
        if (currency != null && !currency.isBlank()) { sql.append(" and jel.currency = ?"); args.add(currency.toUpperCase()); }
        if (accountNumber != null) { sql.append(" and la.account_number = ?"); args.add(accountNumber); }
        if (extraWhere != null) { sql.append(extraWhere); }
        sql.append(" order by la.account_number, je.entry_date, je.id, jel.line_number");

        return jdbc.queryForList(sql.toString(), args.toArray()).stream()
                .map(row -> new Row(
                        String.valueOf(row.get("account_number")),
                        String.valueOf(row.get("account_name")),
                        row.get("entry_date") == null ? "" : String.valueOf(row.get("entry_date")),
                        String.valueOf(row.get("status")),
                        String.valueOf(row.get("account_type")),
                        money(row.get("debit_amount")),
                        money(row.get("credit_amount")),
                        BigDecimal.ZERO))
                .collect(Collectors.toList());
    }

    private Long activeYear() {
        List<Long> ids = jdbc.queryForList(
                "select id from fiscal_year where status = 'OPEN' and deleted = false order by start_date desc limit 1",
                Long.class);
        return ids.isEmpty() ? null : ids.get(0);
    }

    private BigDecimal money(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal decimal) return decimal;
        if (value instanceof Number number) return BigDecimal.valueOf(number.doubleValue());
        return new BigDecimal(String.valueOf(value));
    }
}
