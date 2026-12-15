package com.edupack.financialcore.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@Tag(name = "Finance General Ledger")
@RequestMapping("/v1/finance/accounting")
@RequiredArgsConstructor
public class AccountingTransactionController {

    private final JdbcTemplate jdbc;

    @GetMapping({"/transactions", "/general-ledger"})
    @Operation(summary = "General ledger / accounting transactions feed (posted journal lines)")
    public List<Map<String, Object>> transactions(@RequestParam(required = false) Long fiscalYearId,
                                                  @RequestParam(required = false) Long fiscalPeriodId,
                                                  @RequestParam(required = false) String accountNumber,
                                                  @RequestParam(required = false) String status) {
        StringBuilder sql = new StringBuilder("""
                select je.id as journal_entry_id, je.entry_number, je.entry_date, je.status as journal_status,
                       je.description as journal_description, je.source_document_type, je.source_document_id,
                       je.fiscal_year_id, je.fiscal_period_id,
                       la.account_number, la.account_name, la.account_type,
                       jel.debit_amount, jel.credit_amount, jel.narration, jel.currency,
                       cc.name as cost_center_name
                from journal_entry_line jel
                join journal_entry je on je.id = jel.journal_entry_id
                join ledger_account la on la.id = jel.ledger_account_id
                left join cost_center cc on cc.id = jel.cost_center_id
                where coalesce(je.deleted, false) = false
                """);
        List<Object> args = new ArrayList<>();
        if (fiscalYearId != null) {
            sql.append(" and je.fiscal_year_id = ?");
            args.add(fiscalYearId);
        }
        if (fiscalPeriodId != null) {
            sql.append(" and je.fiscal_period_id = ?");
            args.add(fiscalPeriodId);
        }
        if (StringUtils.hasText(accountNumber)) {
            sql.append(" and upper(la.account_number) = ?");
            args.add(accountNumber.trim().toUpperCase(Locale.ROOT));
        }
        if (StringUtils.hasText(status)) {
            sql.append(" and upper(je.status) = ?");
            args.add(status.trim().toUpperCase(Locale.ROOT));
        } else {
            sql.append(" and je.status = 'POSTED'");
        }
        sql.append(" order by je.entry_date desc, je.id desc, jel.line_number asc limit 1000");

        return jdbc.query(sql.toString(), (rs, rowNum) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("journalEntryId", rs.getLong("journal_entry_id"));
            row.put("entryNumber", rs.getString("entry_number"));
            Date entryDate = rs.getDate("entry_date");
            row.put("entryDate", entryDate == null ? null : entryDate.toLocalDate().toString());
            row.put("status", rs.getString("journal_status"));
            row.put("journalDescription", rs.getString("journal_description"));
            row.put("sourceDocumentType", rs.getString("source_document_type"));
            row.put("sourceDocumentId", rs.getObject("source_document_id"));
            row.put("fiscalYearId", rs.getObject("fiscal_year_id"));
            row.put("fiscalPeriodId", rs.getObject("fiscal_period_id"));
            row.put("accountNumber", rs.getString("account_number"));
            row.put("accountName", rs.getString("account_name"));
            row.put("accountType", rs.getString("account_type"));
            BigDecimal debit = rs.getBigDecimal("debit_amount");
            BigDecimal credit = rs.getBigDecimal("credit_amount");
            row.put("debitAmount", debit == null ? BigDecimal.ZERO : debit);
            row.put("creditAmount", credit == null ? BigDecimal.ZERO : credit);
            row.put("narration", rs.getString("narration"));
            row.put("currency", rs.getString("currency"));
            row.put("costCenterName", rs.getString("cost_center_name"));
            return row;
        }, args.toArray());
    }
}
