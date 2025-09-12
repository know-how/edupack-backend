package com.edupack.Payroll.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Payroll.context.Models.HumanResourcePayrollTaxBracket;
import com.edupack.Payroll.context.services.HumanResourcePayrollTaxBracketService;
import com.edupack.Payroll.context.services.commands.CreateTaxBracket;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    @GetMapping("/all-payroll-tax-bracket-pageable")
    @Operation(summary = "Get All Payroll Tax Bracket Pageable")
    public Page<HumanResourcePayrollTaxBracket> getAllPageableTaxBracket(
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
        return  taxBracketService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Human Resource Payroll Tax Bracket")
    @GetMapping("/activate-payroll-tax-bracket/{taxBracketId}/{status}")
    public HumanResourcePayrollTaxBracket activateLeaveType(
            @PathVariable("taxBracketId") Long taxBracketId,
            @PathVariable("status") boolean status) {
        return taxBracketService.activateOrDeactivate(taxBracketId, status);
    }

    @GetMapping("/get-tax-bracket-by-id/{taxBracketId}")
    @Operation(summary = "Get Tax Bracket by id")
    public HumanResourcePayrollTaxBracket getTaxBracket(@PathVariable Long taxBracketId) {
        return taxBracketService.findById(taxBracketId);
    }

    @DeleteMapping("/soft-delete-tax-bracket/{taxBracketId}")
    @Operation(summary = "Delete tax bracket by id")
    public void softDelete(@PathVariable Long taxBracketId){
        taxBracketService.pseudoDelete(taxBracketId);
    }

    @DeleteMapping("/delete-tax-bracket/{taxBracketId}")
    @Operation(summary = "Delete tax bracket by id")
    public void delete(@PathVariable Long taxBracketId){
        taxBracketService.delete(taxBracketId);
    }

}
