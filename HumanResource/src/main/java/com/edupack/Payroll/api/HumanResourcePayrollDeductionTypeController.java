package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollDeductionType;
import com.edupack.Payroll.context.services.HumanResourcePayrollDeductionTypeService;
import com.edupack.Payroll.context.services.commands.CreateDeductionType;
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
public class HumanResourcePayrollDeductionTypeController {
    private final HumanResourcePayrollDeductionTypeService deductionTypeService;
    public HumanResourcePayrollDeductionTypeController(HumanResourcePayrollDeductionTypeService deductionTypeService) {
        this.deductionTypeService = deductionTypeService;
    }
    
    @PostMapping("/create-deduction-type")
    @Operation(summary = "Create Deduction Type")
    public HumanResourcePayrollDeductionType createDeductionType(@RequestBody CreateDeductionType createDeductionType) {
        return deductionTypeService.create(createDeductionType);
    }
    
    @PutMapping("/update-deduction-type/{deductionTypeId}")
    @Operation(summary = "Update Deduction Type")
    public HumanResourcePayrollDeductionType updateDeductionType(@RequestBody CreateDeductionType updateDeductionTypeContext, @PathVariable Long deductionTypeId) {
        updateDeductionTypeContext.setId(deductionTypeId);
        return deductionTypeService.update(updateDeductionTypeContext);
    }
    
    @GetMapping("/all-deduction-types")
    @Operation(summary = "Get All Deduction Types")
    public Collection<HumanResourcePayrollDeductionType> getAllDeductionType() {
        return  deductionTypeService.findAllAndDeletedIsFalse();
    }
    
    @GetMapping("/get-deduction-type-by-id/{deductionTypeId}")
    @Operation(summary = "Get Deduction Type by id")
    public HumanResourcePayrollDeductionType getDeductionType(@PathVariable Long deductionTypeId) {
        return deductionTypeService.findById(deductionTypeId);
    }
    
    @DeleteMapping("/delete-deduction-type/{deductionTypeId}")
    @Operation(summary = "Delete deduction type by id")
    public void delete(@PathVariable Long deductionTypeId){
        deductionTypeService.delete(deductionTypeId);
    }

}
