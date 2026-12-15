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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@RestController
@Tag(name = "Finance Chart of Accounts")
@RequestMapping("/v1/finance/chart-of-accounts")
@RequiredArgsConstructor
public class ChartOfAccountController {

    private static final Set<String> ACCOUNT_TYPES = Set.of("ASSET", "LIABILITY", "EQUITY", "REVENUE", "EXPENSE");
    private static final Set<String> NORMAL_BALANCES = Set.of("DEBIT", "CREDIT");

    private final ChartOfAccountRepository repository;
    private final LedgerAccountRepository ledgerAccountRepository;
    private final FiscalYearRepository fiscalYearRepository;

    @GetMapping
    @Operation(summary = "List chart of accounts")
    public List<ChartOfAccount> list(@RequestParam(required = false) String search,
                                     @RequestParam(required = false) String accountType) {
        String needle = StringUtils.hasText(search) ? search.trim().toLowerCase(Locale.ROOT) : null;
        String type = StringUtils.hasText(accountType) ? accountType.trim().toUpperCase(Locale.ROOT) : null;
        return repository.findByDeletedFalseOrderByAccountNumberAsc().stream()
                .filter(account -> type == null || type.equalsIgnoreCase(account.getAccountType()))
                .filter(account -> needle == null
                        || (account.getAccountNumber() + " " + account.getAccountName() + " "
                        + (account.getDescription() == null ? "" : account.getDescription()))
                        .toLowerCase(Locale.ROOT).contains(needle))
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a chart of account")
    public ChartOfAccount get(@PathVariable Long id) {
        return require(id);
    }

    @PostMapping
    @Operation(summary = "Create a chart of account")
    @Transactional
    public ResponseEntity<ChartOfAccount> create(@RequestBody ChartOfAccount input) {
        if (input == null) {
            throw new InvalidRequestException("Chart of account payload is required");
        }
        normalizeAndValidate(input);
        if (repository.existsByAccountNumberIgnoreCaseAndDeletedFalse(input.getAccountNumber())) {
            throw new InvalidRequestException("Account number " + input.getAccountNumber() + " already exists");
        }
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        input.setParentAccount(resolveParent(input.getParentAccount() == null ? null : input.getParentAccount().getId()));
        if (!StringUtils.hasText(input.getStatus())) {
            input.setStatus("ACTIVE");
        }
        ChartOfAccount saved = repository.save(input);
        initializeLedgerAccounts(saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a chart of account")
    @Transactional
    public ChartOfAccount update(@PathVariable Long id, @RequestBody ChartOfAccount input) {
        if (input == null) {
            throw new InvalidRequestException("Chart of account payload is required");
        }
        ChartOfAccount existing = require(id);
        normalizeAndValidate(input);
        repository.findByAccountNumberIgnoreCaseAndDeletedFalse(input.getAccountNumber())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new InvalidRequestException("Account number " + input.getAccountNumber() + " already exists");
                });
        String oldNumber = existing.getAccountNumber();
        existing.setAccountNumber(input.getAccountNumber());
        existing.setAccountName(input.getAccountName());
        existing.setAccountType(input.getAccountType());
        existing.setNormalBalance(input.getNormalBalance());
        existing.setDescription(input.getDescription());
        existing.setFinancialCategoryClassId(input.getFinancialCategoryClassId());
        existing.setFinancialCategorySubClassId(input.getFinancialCategorySubClassId());
        existing.setFinancialCategoryId(input.getFinancialCategoryId());
        existing.setBillable(input.getBillable());
        existing.setTaxable(input.getTaxable());
        existing.setStatus(StringUtils.hasText(input.getStatus()) ? input.getStatus() : existing.getStatus());
        existing.setType(input.getType());
        existing.setBankAccount(input.getBankAccount());
        existing.setScope(input.getScope());
        existing.setPrice(input.getPrice());
        existing.setParentAccount(resolveParent(input.getParentAccount() == null ? null : input.getParentAccount().getId()));
        ChartOfAccount saved = repository.save(existing);

        for (LedgerAccount account : ledgerAccountRepository.findByAccountNumberAndDeletedFalse(oldNumber)) {
            account.setAccountNumber(saved.getAccountNumber());
            account.setAccountName(saved.getAccountName());
            account.setAccountType(saved.getAccountType());
            account.setNormalBalance(saved.getNormalBalance());
            account.setDescription(saved.getDescription());
            account.setParentAccount(saved);
            ledgerAccountRepository.save(account);
        }
        return saved;
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (soft) a chart of account")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ChartOfAccount existing = require(id);
        existing.setDeleted(true);
        existing.setActive(false);
        repository.save(existing);
        for (LedgerAccount account : ledgerAccountRepository.findByAccountNumberAndDeletedFalse(existing.getAccountNumber())) {
            account.setDeleted(true);
            account.setActive(false);
            ledgerAccountRepository.save(account);
        }
        return ResponseEntity.noContent().build();
    }

    private ChartOfAccount require(Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Chart of account not found: " + id));
    }

    private ChartOfAccount resolveParent(Long parentId) {
        if (parentId == null) {
            return null;
        }
        return repository.findByIdAndDeletedFalse(parentId)
                .orElseThrow(() -> new RecordNotFoundException("Parent account not found: " + parentId));
    }

    private void normalizeAndValidate(ChartOfAccount input) {
        if (!StringUtils.hasText(input.getAccountNumber())) {
            throw new InvalidRequestException("Account number is required");
        }
        if (!StringUtils.hasText(input.getAccountName())) {
            throw new InvalidRequestException("Account name is required");
        }
        if (!StringUtils.hasText(input.getAccountType())) {
            throw new InvalidRequestException("Account type is required");
        }
        String type = input.getAccountType().trim().toUpperCase(Locale.ROOT);
        if (!ACCOUNT_TYPES.contains(type)) {
            throw new InvalidRequestException("Account type must be one of " + ACCOUNT_TYPES);
        }
        input.setAccountType(type);
        if (!StringUtils.hasText(input.getNormalBalance())) {
            input.setNormalBalance(type.equals("ASSET") || type.equals("EXPENSE") ? "DEBIT" : "CREDIT");
        }
        String normal = input.getNormalBalance().trim().toUpperCase(Locale.ROOT);
        if (!NORMAL_BALANCES.contains(normal)) {
            throw new InvalidRequestException("Normal balance must be DEBIT or CREDIT");
        }
        input.setNormalBalance(normal);
        input.setAccountNumber(input.getAccountNumber().trim().toUpperCase(Locale.ROOT));
        input.setAccountName(input.getAccountName().trim());
    }

    private void initializeLedgerAccounts(ChartOfAccount account) {
        for (FiscalYear year : fiscalYearRepository.findByStatusAndDeletedFalse("OPEN")) {
            if (ledgerAccountRepository.existsByAccountNumberAndFiscalYearId(account.getAccountNumber(), year.getId())) {
                continue;
            }
            LedgerAccount ledger = new LedgerAccount();
            ledger.setAccountNumber(account.getAccountNumber());
            ledger.setAccountName(account.getAccountName());
            ledger.setAccountType(account.getAccountType());
            ledger.setNormalBalance(account.getNormalBalance());
            ledger.setOpeningBalance(java.math.BigDecimal.ZERO);
            ledger.setCurrentBalance(java.math.BigDecimal.ZERO);
            ledger.setFiscalYear(year);
            ledger.setParentAccount(account);
            ledger.setDescription(account.getDescription());
            ledger.setActive(true);
            ledger.setDeleted(false);
            ledgerAccountRepository.save(ledger);
        }
    }
}
