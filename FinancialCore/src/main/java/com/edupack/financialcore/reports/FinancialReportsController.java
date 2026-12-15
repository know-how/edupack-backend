package com.edupack.financialcore.reports;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Financial Reports")
@RequestMapping("/v1/financials/reports")
public class FinancialReportsController {

    private final FinancialReportService service;

    public FinancialReportsController(FinancialReportService service) {
        this.service = service;
    }

    @GetMapping("/ledger")
    @Operation(summary = "Account ledger with a running balance")
    public FinancialReport ledger(@RequestParam(required = false) String accountNumber,
                                  @RequestParam(required = false) Long fiscalYearId,
                                  @RequestParam(required = false) Long periodId,
                                  @RequestParam(required = false) Long campusId,
                                  @RequestParam(required = false) String currency) {
        return service.accountLedger(accountNumber, fiscalYearId, periodId, campusId, currency);
    }

    @GetMapping("/trial-balance")
    @Operation(summary = "Trial balance: total debit balances must equal total credit balances")
    public FinancialReport trialBalance(@RequestParam(required = false) Long fiscalYearId,
                                        @RequestParam(required = false) Long periodId,
                                        @RequestParam(required = false) Long campusId,
                                        @RequestParam(required = false) String currency) {
        return service.trialBalance(fiscalYearId, periodId, campusId, currency);
    }

    @GetMapping("/cashbook")
    @Operation(summary = "Cashbook for cash and bank accounts")
    public FinancialReport cashbook(@RequestParam(required = false) Long fiscalYearId,
                                    @RequestParam(required = false) Long periodId,
                                    @RequestParam(required = false) Long campusId,
                                    @RequestParam(required = false) String currency) {
        return service.cashbook(fiscalYearId, periodId, campusId, currency);
    }

    @GetMapping("/journal-register")
    @Operation(summary = "Journal register / journal book")
    public FinancialReport journalRegister(@RequestParam(required = false) Long fiscalYearId,
                                           @RequestParam(required = false) Long periodId,
                                           @RequestParam(required = false) Long campusId,
                                           @RequestParam(required = false) String currency) {
        return service.journalRegister(fiscalYearId, periodId, campusId, currency);
    }

    @GetMapping("/income-statement")
    @Operation(summary = "Income and expenditure statement")
    public FinancialReport incomeStatement(@RequestParam(required = false) Long fiscalYearId,
                                           @RequestParam(required = false) Long periodId,
                                           @RequestParam(required = false) Long campusId,
                                           @RequestParam(required = false) String currency) {
        return service.incomeStatement(fiscalYearId, periodId, campusId, currency);
    }

    @GetMapping("/balance-sheet")
    @Operation(summary = "Balance sheet: assets = liabilities + equity")
    public FinancialReport balanceSheet(@RequestParam(required = false) Long fiscalYearId,
                                        @RequestParam(required = false) Long periodId,
                                        @RequestParam(required = false) Long campusId,
                                        @RequestParam(required = false) String currency) {
        return service.balanceSheet(fiscalYearId, periodId, campusId, currency);
    }

    @GetMapping("/cash-flow")
    @Operation(summary = "Cash flow statement")
    public FinancialReport cashFlow(@RequestParam(required = false) Long fiscalYearId,
                                    @RequestParam(required = false) Long periodId,
                                    @RequestParam(required = false) Long campusId,
                                    @RequestParam(required = false) String currency) {
        return service.cashFlow(fiscalYearId, periodId, campusId, currency);
    }
}
