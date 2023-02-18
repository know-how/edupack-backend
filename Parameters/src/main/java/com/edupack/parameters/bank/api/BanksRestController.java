package com.edupack.parameters.bank.api;

import com.edupack.parameters.bank.context.Bank;
import com.edupack.parameters.bank.context.BankCommand;
import com.edupack.parameters.bank.context.BankService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author Wilson Chiviti
 * @created 20/06/2020 - 14:43
 * @project transactions-engine
 */
@RestController
@Api(tags = "Banks")
public class BanksRestController {

    private final BankService bankService;

    public BanksRestController(BankService bankService) {
        this.bankService = bankService;
    }

    @GetMapping("/v1/banks")
    @ApiOperation("Get Bank Sort Codes")
    public Page<Bank> getAll(@PageableDefault(sort = "name") Pageable pageable,
                             @RequestParam(required = false) String search) {
        return bankService.findAll(pageable, search);
    }

    @GetMapping("/v1/banks/all")
    @ApiOperation("Get All Bank Sort Codes")
    public Collection<Bank> getAll() {
        return bankService.findAll();
    }

    @GetMapping("/v1/banks/{bankId}")
    @ApiOperation("Get a Bank by Id")
    public Bank getBank(@PathVariable long bankId) {
        return bankService.findById(bankId);
    }

    @GetMapping("/system/v1/banks/by-code")
    @ApiOperation("Get a System Bank by Id")
    public Bank getSystemBank(@RequestParam String bankCode) {
        return bankService.findByCode(bankCode);
    }

    @PostMapping("/v1/banks")
    @ApiOperation("Create Bank")
    public Bank create(@RequestBody BankCommand createBankContext) {
        return bankService.create(createBankContext);
    }

    @PutMapping("/v1/banks/{bankId}")
    @ApiOperation("Update Bank")
    public Bank update(@RequestBody BankCommand updateBankContext, @PathVariable long bankId) {
        updateBankContext.setId(bankId);
        return bankService.update(updateBankContext);
    }

    @DeleteMapping("/v1/banks/{bankId}")
    @ApiOperation("Delete Bank Sort Code")
    public void delete(@PathVariable long bankId) {
        bankService.delete(bankId);
    }
    
}
