package com.edupack.feesmanagement.api;

import com.edupack.feesmanagement.Models.Discount;
import com.edupack.feesmanagement.Models.Discount;
import com.edupack.feesmanagement.services.DiscountService;
import com.edupack.feesmanagement.services.commands.CreateDiscountCommand;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.api
 * @DATE : 04/28/2025
 */
@RestController
@RequestMapping("/v1/fees-management")
public class DiscountController {
    private final DiscountService discountService;
    public DiscountController(DiscountService discountService) {
        this.discountService = discountService;
    }

    @PostMapping("/fee-discount/create")
    @Operation(summary ="Create discount")
    public Discount createDiscount(@RequestBody CreateDiscountCommand createDiscountCommand) {
        return discountService.create(createDiscountCommand);
    }

    @GetMapping("/fee-discount/all")
    @Operation(summary ="Get all discount")
    public Collection<Discount> getFeesComponent(){
        return discountService.findAll();
    }

    @PatchMapping("/fee-discount/update/{discountId}")
    @Operation(summary = "Update fee component")
    public Discount update(@PathVariable long discountId, @RequestBody CreateDiscountCommand createDiscountCommand){
        createDiscountCommand.setId(discountId);
        return discountService.update(createDiscountCommand);
    }

    @DeleteMapping("/delete-fee-discount/{discountId}")
    @Operation(summary = "Permanently Delete discount")
    public void delete(@PathVariable long discountId) {
        discountService.delete(discountId);
    }

    @DeleteMapping("/soft-delete-fee-discount/{discountId}")
    @Operation(summary = "Soft Delete discount")
    public void softDelete(@PathVariable long discountId) {
        discountService.pseudoDelete(discountId);
    }
}
