package com.edupack.feesmanagement.api;

import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.feesmanagement.Models.FeeComponent;
import com.edupack.feesmanagement.Models.FeeType;
import com.edupack.feesmanagement.services.FeeComponentService;
import com.edupack.feesmanagement.services.commands.CreateFeeComponent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.api
 * @DATE : 04/28/2025
 */
@RestController
@Tag(name = "Fees Management")
@RequestMapping("/v1/fees-management")
public class FeeComponentController {
    private final FeeComponentService feeComponentService;
    public FeeComponentController(FeeComponentService feeComponentService) {
        this.feeComponentService = feeComponentService;
    }

    @PostMapping("/fee-component/create")
    @Operation(summary ="Create fee components")
    public FeeComponent createFeeComponent(@RequestBody CreateFeeComponent createFeeComponent) {
        return feeComponentService.create(createFeeComponent);
    }

    @GetMapping("/fees-component/all")
    @Operation(summary ="Get all fees components")
    public Collection<FeeComponent> getFeesComponent(){
        return feeComponentService.findAll();
    }

    @PatchMapping("/fee-component/update/{feeComponentId}")
    @Operation(summary = "Update fee component")
    public FeeComponent update(@PathVariable long feeComponentId, @RequestBody CreateFeeComponent createFeeComponent){
        createFeeComponent.setId(feeComponentId);
        return feeComponentService.update(createFeeComponent);
    }

    @DeleteMapping("/delete-fee-component/{feeComponentId}")
    @Operation(summary = "Permanently Delete fee Component")
    public void delete(@PathVariable long feeComponentId) {
        feeComponentService.delete(feeComponentId);
    }

    @DeleteMapping("/soft-delete-fee-component/{feeComponentId}")
    @Operation(summary = "Soft Delete fee component")
    public void softDelete(@PathVariable long feeComponentId) {
        feeComponentService.pseudoDelete(feeComponentId);
    }
}
