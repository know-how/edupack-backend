package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollTaxBracket;
import com.edupack.Payroll.context.services.HumanResourcePayrollTaxBracketService;
import com.edupack.Payroll.context.services.commands.CreateTaxBracket;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.api
 * @DATE : 01/23/2025
 */
@RestController
@Tag(name = "Human Resource Payroll")
@RequestMapping("/v1/hr/payroll")
public class HumanResourcePayrollTaxBracketController {
    private final HumanResourcePayrollTaxBracketService taxBracketService;
    public HumanResourcePayrollTaxBracketController(HumanResourcePayrollTaxBracketService taxBracketService) {
        this.taxBracketService = taxBracketService;
    }

    @PostMapping("/create-tax-bracket")
    @Operation(summary = "Create Tax Bracket")
    public HumanResourcePayrollTaxBracket createTaxBracket(@RequestBody CreateTaxBracket createTaxBracket) {
        return  taxBracketService.create(createTaxBracket);
    }

    @PutMapping("/update-tax-bracket/{taxBracketId}")
    @Operation(summary = "Update Tax Bracket")
    public HumanResourcePayrollTaxBracket updateTaxBracket(@RequestBody CreateTaxBracket updateTaxBracketContext, @PathVariable Long taxBracketId) {
        updateTaxBracketContext.setId(taxBracketId);
        return taxBracketService.update(updateTaxBracketContext);
    }

    @GetMapping("/all-tax-brackets")
    @Operation(summary = "Get All Tax Brackets")
    public Collection<HumanResourcePayrollTaxBracket> getAllTaxBracket() {
        return  taxBracketService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/get-tax-bracket-by-id/{taxBracketId}")
    @Operation(summary = "Get Tax Bracket by id")
    public HumanResourcePayrollTaxBracket getTaxBracket(@PathVariable Long taxBracketId) {
        return taxBracketService.findById(taxBracketId);
    }

    @DeleteMapping("/delete-tax-bracket/{taxBracketId}")
    @Operation(summary = "Delete tax bracket by id")
    public void delete(@PathVariable Long taxBracketId){
        taxBracketService.delete(taxBracketId);
    }

}
