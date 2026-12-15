package com.edupack.financialcore.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.LedgerAccount;
import com.edupack.financialcore.Repositories.LedgerAccountRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Finance Ledger Accounts")
@RequestMapping("/v1/finance/ledger-accounts")
@RequiredArgsConstructor
public class LedgerAccountController {

    private final LedgerAccountRepository repository;

    @GetMapping
    @Operation(summary = "List ledger accounts, optionally by fiscal year")
    public List<LedgerAccount> list(@RequestParam(required = false) Long fiscalYearId) {
        if (fiscalYearId != null) {
            return repository.findByFiscalYearIdAndDeletedFalseOrderByAccountNumberAsc(fiscalYearId);
        }
        return repository.findByDeletedFalseOrderByAccountNumberAsc();
    }

    @GetMapping("/{id}")
    public LedgerAccount get(@PathVariable Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Ledger account not found: " + id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update ledger account opening balance / description")
    public LedgerAccount update(@PathVariable Long id, @RequestBody LedgerAccount input) {
        if (input == null) {
            throw new InvalidRequestException("Ledger account payload is required");
        }
        LedgerAccount existing = repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Ledger account not found: " + id));
        if (input.getOpeningBalance() != null) {
            existing.setOpeningBalance(input.getOpeningBalance());
        }
        if (input.getCurrentBalance() != null) {
            existing.setCurrentBalance(input.getCurrentBalance());
        }
        if (input.getDescription() != null) {
            existing.setDescription(input.getDescription());
        }
        if (input.getAccountName() != null) {
            existing.setAccountName(input.getAccountName());
        }
        return repository.save(existing);
    }
}
