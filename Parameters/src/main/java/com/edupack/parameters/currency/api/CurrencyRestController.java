package com.edupack.parameters.currency.api;

import com.edupack.parameters.currency.context.services.commands.CreateSystemCurrencyCommand;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.edupack.parameters.currency.context.services.CurrencyService;
import com.edupack.parameters.currency.context.services.commands.CreateSystemCurrencyCommand;
import com.edupack.parameters.currency.context.services.commands.UpdateCurrencyCommand;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author Knowledge Kwaramba
 * @created 20/06/2020 - 14:43
 * @project transactions-engine
 */
@RestController
@Tag(name = "Human Resource Leave")
@RequestMapping("/v1/financials")
@AllArgsConstructor
public class CurrencyRestController {
    
    private final CurrencyService currencyService;

    @GetMapping("/all-currencies-pageable")
    @ApiOperation("Get Currencies")
    public Page<SystemCurrency> getAll(@PageableDefault(sort = "name") Pageable pageable,
                                       @RequestParam(required = false) String search) {
        return currencyService.findAll(pageable, search);
    }

    @GetMapping("/all-currencies")
    @ApiOperation("Get All Currencies")
    public Collection<SystemCurrency> getAll() {
        return currencyService.findAll();
    }

    @GetMapping("/currencies/active")
    @ApiOperation("Get Active Currencies")
    public Page<SystemCurrency> getActive(@PageableDefault(sort = "name") Pageable pageable) {
        return currencyService.findAllActive(pageable);
    }

    @GetMapping("/all-active-currencies")
    @ApiOperation("Get Active Currencies")
    public Collection<SystemCurrency> getAllActive() {
        return currencyService.findAllActive();
    }

    @GetMapping("/get-currency-by-id/{currencyId}")
    @ApiOperation("Get a Currency by Id")
    public SystemCurrency getCurrency(@PathVariable long currencyId) {
        return currencyService.findById(currencyId);
    }

    @GetMapping("/get-currency-by-code/{currencyCode}")
    @ApiOperation("Get a System Currency by code")
    public SystemCurrency getSystemCurrency(@RequestParam String currencyCode) {
        return currencyService.findByCode(currencyCode);
    }

    @PostMapping("/create-currency")
    @ApiOperation("Create Currency")
    public SystemCurrency create(@RequestBody CreateSystemCurrencyCommand createCurrencyContext) {
        System.out.println("createCurrencyContext: " + createCurrencyContext);
        return currencyService.create(createCurrencyContext);
    }

    @PutMapping("/update-currency/{currencyId}")
    @ApiOperation("Update Currency")
    public SystemCurrency update(@RequestBody UpdateCurrencyCommand updateCurrencyContext, @PathVariable long currencyId) {
        updateCurrencyContext.setId(currencyId);
        return currencyService.update(updateCurrencyContext);
    }

    @DeleteMapping("/soft-delete-currency/{currencyId}")
    @Operation(summary = "Delete currency by id")
    public void softDelete(@PathVariable Long currencyId){
        currencyService.pseudoDelete(currencyId);
    }

    @Operation(summary = "Activate/Deactivate Human Resource Leave Type")
    @GetMapping("/activate-currency/{currencyId}/{status}")
    public SystemCurrency activateLeaveType(
            @PathVariable("currencyId") Long currencyId,
            @PathVariable("status") boolean status) {
        return currencyService.activateOrDeactivate(currencyId, status);
    }

    @DeleteMapping("/permenantly-delete-currency/{currencyId}")
    @ApiOperation("Delete a Currency by Id")
    public void delete(@PathVariable long currencyId) {
        currencyService.delete(currencyId);
    }


}
