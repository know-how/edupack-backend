package com.edupack.parameters.currency.api;

import com.edupack.parameters.currency.context.CreateCurrencyCommand;
import com.edupack.parameters.currency.context.Currency;
import com.edupack.parameters.currency.context.CurrencyService;
import com.edupack.parameters.currency.context.UpdateCurrencyCommand;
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
@Api(tags = "Currencies")
public class CurrencyRestController {
    
    private final CurrencyService currencyService;

    public CurrencyRestController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @GetMapping("/v1/currencies")
    @ApiOperation("Get Currencies")
    public Page<Currency> getAll(@PageableDefault(sort = "name") Pageable pageable,
                                 @RequestParam(required = false) String search) {
        return currencyService.findAll(pageable, search);
    }

    @GetMapping("/v1/currencies/all")
    @ApiOperation("Get All Currencies")
    public Collection<Currency> getAll() {
        return currencyService.findAll();
    }

    @GetMapping("/v1/currencies/active")
    @ApiOperation("Get Active Currencies")
    public Page<Currency> getActive(@PageableDefault(sort = "name") Pageable pageable) {
        return currencyService.findAllActive(pageable);
    }

    @GetMapping("/v1/currencies/all-active")
    @ApiOperation("Get Active Currencies")
    public Collection<Currency> getAllActive() {
        return currencyService.findAllActive();
    }

    @GetMapping("/v1/currencies/{currencyId}")
    @ApiOperation("Get a Currency by Id")
    public Currency getCurrency(@PathVariable long currencyId) {
        return currencyService.findById(currencyId);
    }

    @DeleteMapping("/v1/currencies/{currencyId}")
    @ApiOperation("Delete a Currency by Id")
    public void delete(@PathVariable long currencyId) {
        currencyService.delete(currencyId);
    }

    @GetMapping("/system/v1/currencies/by-code")
    @ApiOperation("Get a System Currency by Id")
    public Currency getSystemCurrency(@RequestParam String currencyCode) {
        return currencyService.findByCode(currencyCode);
    }

    @PostMapping("/v1/currencies")
    @ApiOperation("Create Currency")
    public Currency create(@RequestBody CreateCurrencyCommand createCurrencyContext) {
        return currencyService.create(createCurrencyContext);
    }

    @PutMapping("/v1/currencies/{currencyId}")
    @ApiOperation("Update Currency")
    public Currency update(@RequestBody UpdateCurrencyCommand updateCurrencyContext, @PathVariable long currencyId) {
        updateCurrencyContext.setId(currencyId);
        return currencyService.update(updateCurrencyContext);
    }
    
}
