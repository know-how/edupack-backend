package com.edupack.parameters.bank.api;

import com.edupack.parameters.bank.context.Bank;
import com.edupack.parameters.bank.context.BankCommand;
import com.edupack.parameters.bank.context.BankService;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.edupack.parameters.currency.context.Repository.SystemCurrencyRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author Wilson Chiviti
 * @created 20/06/2020 - 14:43
 * @project transactions-engine
 */
@RestController
@Tag(name = "System Settings")
@RequestMapping("/v1/settings/bank")
@AllArgsConstructor
public class BanksRestController {

    private final BankService bankService;
    private final SystemCurrencyRepository currencyRepository;

    private Bank enrich(Bank bank) {
        if (bank != null && bank.getCurrencyId() != null) {
            currencyRepository.findById(bank.getCurrencyId()).ifPresent(currency -> {
                bank.setCurrencyName(currency.getName());
                bank.setCurrencyCode(currency.getCode());
            });
        }
        return bank;
    }

    @GetMapping("/banks-pagination")
    @Operation(summary ="Get Bank Sort Codes")
    public Page<Bank> getAllPageableBanks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        Page<Bank> result = bankService.findAllAndDeletedIsFalse(pageable, searchQuery);
        result.getContent().forEach(this::enrich);
        return result;
    }

    @GetMapping("/get-all-banks")
    @Operation(summary ="Get All Bank Sort Codes")
    public Collection<Bank> getAll() {
        Collection<Bank> banks = bankService.findAll();
        banks.forEach(this::enrich);
        return banks;
    }

    @GetMapping("/v1/banks/{bankId}")
    @Operation(summary ="Get a Bank by Id")
    public Bank getBank(@PathVariable long bankId) {
        return enrich(bankService.findById(bankId));
    }

    @GetMapping("/system/v1/banks/by-code")
    @Operation(summary ="Get a System Bank by Id")
    public Bank getSystemBank(@RequestParam String bankCode) {
        return bankService.findByCode(bankCode);
    }

    @PostMapping("/v1/banks")
    @Operation(summary ="Create Bank")
    public Bank create(@RequestBody BankCommand createBankContext) {
        return enrich(bankService.create(createBankContext));
    }

    @PutMapping("/v1/banks/{bankId}")
    @Operation(summary ="Update Bank")
    public Bank update(@RequestBody BankCommand updateBankContext, @PathVariable long bankId) {
        updateBankContext.setId(bankId);
        return enrich(bankService.update(updateBankContext));
    }

    @DeleteMapping("/v1/banks/{bankId}")
    @Operation(summary ="Delete Bank Sort Code")
    public void delete(@PathVariable long bankId) {
        bankService.delete(bankId);
    }
    
}
