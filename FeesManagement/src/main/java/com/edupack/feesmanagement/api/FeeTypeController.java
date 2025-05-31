package com.edupack.feesmanagement.api;

import com.edupack.feesmanagement.Models.FeeType;
import com.edupack.feesmanagement.services.FeeTypeService;
import com.edupack.feesmanagement.services.commands.CreateFeeType;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.api
 * @DATE : 04/28/2025
 */
@RestController
public class FeeTypeController {
    private final FeeTypeService feeTypeService;
    public FeeTypeController(FeeTypeService feeTypeService) {
        this.feeTypeService = feeTypeService;
    }

    @PostMapping("/fee-feeType/create")
    @Operation(summary ="Create feeType")
    public FeeType createFeeType(@RequestBody CreateFeeType createFeeType) {
        return feeTypeService.create(createFeeType);
    }

    @GetMapping("/fee-feeType/all")
    @Operation(summary ="Get all feeType")
    public Collection<FeeType> getFeeType(){
        return feeTypeService.findAll();
    }

    @PatchMapping("/fee-feeType/update/{feeTypeId}")
    @Operation(summary = "Update fee component")
    public FeeType update(@PathVariable long feeTypeId, @RequestBody CreateFeeType createFeeType){
        createFeeType.setId(feeTypeId);
        return feeTypeService.update(createFeeType);
    }

    @DeleteMapping("/delete-fee-feeType/{feeTypeId}")
    @Operation(summary = "Permanently Delete feeType")
    public void delete(@PathVariable long feeTypeId) {
        feeTypeService.delete(feeTypeId);
    }

    @DeleteMapping("/soft-delete-fee-feeType/{feeTypeId}")
    @Operation(summary = "Soft Delete feeType")
    public void softDelete(@PathVariable long feeTypeId) {
        feeTypeService.pseudoDelete(feeTypeId);
    }
}
