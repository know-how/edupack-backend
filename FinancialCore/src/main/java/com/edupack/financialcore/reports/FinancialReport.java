package com.edupack.financialcore.reports;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record FinancialReport(
        String report,
        String title,
        List<Section> sections,
        Map<String, BigDecimal> totals,
        boolean balanced,
        List<String> notes
) {
    public record Row(
            String reference,
            String description,
            String date,
            String status,
            String accountType,
            BigDecimal debit,
            BigDecimal credit,
            BigDecimal balance
    ) {
    }

    public record Section(String label, List<Row> rows) {
    }
}
