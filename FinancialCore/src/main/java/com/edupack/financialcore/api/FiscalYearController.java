package com.edupack.financialcore.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.ChartOfAccount;
import com.edupack.financialcore.Model.FiscalYear;
import com.edupack.financialcore.Model.LedgerAccount;
import com.edupack.financialcore.Repositories.ChartOfAccountRepository;
import com.edupack.financialcore.Repositories.FiscalYearRepository;
import com.edupack.financialcore.Repositories.LedgerAccountRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@RestController
@Tag(name = "Finance Fiscal Years")
@RequestMapping("/v1/finance/fiscal-years")
@RequiredArgsConstructor
public class FiscalYearController {

    private static final Set<String> STATUSES = Set.of("OPEN", "CLOSED", "PENDING");

    private final FiscalYearRepository repository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final LedgerAccountRepository ledgerAccountRepository;

    @GetMapping
    @Operation(summary = "List fiscal years")
    public List<FiscalYear> list() {
        return repository.findByDeletedFalseOrderByStartDateDesc();
    }

    @GetMapping("/{id}")
    public FiscalYear get(@PathVariable Long id) {
        return require(id);
    }

    @PostMapping
    @Operation(summary = "Create a fiscal year and initialise ledger accounts")
    @Transactional
    public ResponseEntity<FiscalYear> create(@RequestBody FiscalYear input) {
        if (input == null) {
            throw new InvalidRequestException("Fiscal year payload is required");
        }
        validate(input, null);
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        FiscalYear saved = repository.save(input);
        initializeLedgerAccounts(saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    @Transactional
    public FiscalYear update(@PathVariable Long id, @RequestBody FiscalYear input) {
        FiscalYear existing = require(id);
        if (input == null) {
            throw new InvalidRequestException("Fiscal year payload is required");
        }
        validate(input, id);
        existing.setYearName(input.getYearName().trim());
        existing.setStartDate(input.getStartDate());
        existing.setEndDate(input.getEndDate());
        existing.setStatus(input.getStatus().trim().toUpperCase(Locale.ROOT));
        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        FiscalYear year = require(id);
        year.setDeleted(true);
        year.setActive(false);
        repository.save(year);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/close")
    public FiscalYear close(@PathVariable Long id) {
        FiscalYear year = require(id);
        year.setStatus("CLOSED");
        return repository.save(year);
    }

    @PostMapping("/{id}/reopen")
    public FiscalYear reopen(@PathVariable Long id) {
        FiscalYear year = require(id);
        year.setStatus("OPEN");
        return repository.save(year);
    }

    @PostMapping("/{id}/initialize-ledger")
    @Operation(summary = "Create missing ledger accounts for all chart-of-account rows")
    public FiscalYear initialize(@PathVariable Long id) {
        FiscalYear year = require(id);
        initializeLedgerAccounts(year);
        return year;
    }

    private void initializeLedgerAccounts(FiscalYear year) {
        for (ChartOfAccount account : chartOfAccountRepository.findByDeletedFalseOrderByAccountNumberAsc()) {
            if (ledgerAccountRepository.existsByAccountNumberAndFiscalYearId(account.getAccountNumber(), year.getId())) {
                continue;
            }
            LedgerAccount ledger = new LedgerAccount();
            ledger.setAccountNumber(account.getAccountNumber());
            ledger.setAccountName(account.getAccountName());
            ledger.setAccountType(account.getAccountType());
            ledger.setNormalBalance(account.getNormalBalance());
            ledger.setOpeningBalance(BigDecimal.ZERO);
            ledger.setCurrentBalance(BigDecimal.ZERO);
            ledger.setFiscalYear(year);
            ledger.setParentAccount(account);
            ledger.setDescription(account.getDescription());
            ledger.setActive(true);
            ledger.setDeleted(false);
            ledgerAccountRepository.save(ledger);
        }
    }

    private void validate(FiscalYear year, Long currentId) {
        if (!StringUtils.hasText(year.getYearName())) {
            throw new InvalidRequestException("Fiscal year name is required");
        }
        if (year.getStartDate() == null || year.getEndDate() == null) {
            throw new InvalidRequestException("Fiscal year start and end dates are required");
        }
        if (year.getEndDate().isBefore(year.getStartDate())) {
            throw new InvalidRequestException("Fiscal year end date cannot be before start date");
        }
        if (!StringUtils.hasText(year.getStatus())) {
            year.setStatus("OPEN");
        }
        String status = year.getStatus().trim().toUpperCase(Locale.ROOT);
        if (!STATUSES.contains(status)) {
            throw new InvalidRequestException("Fiscal year status must be OPEN, CLOSED or PENDING");
        }
        year.setStatus(status);
        year.setYearName(year.getYearName().trim());
        repository.findByYearNameIgnoreCaseAndDeletedFalse(year.getYearName())
                .filter(other -> currentId == null || !other.getId().equals(currentId))
                .ifPresent(other -> {
                    throw new InvalidRequestException("Fiscal year " + year.getYearName() + " already exists");
                });
    }

    private FiscalYear require(Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Fiscal year not found: " + id));
    }
}
