package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Payroll.context.services.HumanResourcePayrollDeductionService;
import com.edupack.Payroll.context.services.commands.CreatePayrollDeduction;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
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
public class HumanResourcePayrollDeductionController {
    private final HumanResourcePayrollDeductionService deductionService;
    public HumanResourcePayrollDeductionController(HumanResourcePayrollDeductionService deductionService) {
        this.deductionService = deductionService;
    }
    @PostMapping("/create-deduction")
    @Operation(summary = "Create HumanResourcePayrollDeduction")
    public HumanResourcePayrollDeduction createDeduction(@RequestBody CreatePayrollDeduction createDeduction) {
        return  deductionService.create(createDeduction);
    }
    @PutMapping("/update-deduction/{deductionId}")
    @Operation(summary = "Update HumanResourcePayrollDeduction")
    public HumanResourcePayrollDeduction updateDeduction(@RequestBody CreatePayrollDeduction updateDeductionContext, @PathVariable Long deductionId) {
        updateDeductionContext.setId(deductionId);
        return deductionService.update(updateDeductionContext);
    }
    
    @GetMapping("/all-deductions")
    @Operation(summary = "Get All Deductions")
    public Collection<HumanResourcePayrollDeduction> getAllDeduction() {
        return deductionService.findAllAndDeletedIsFalse();
    }
    
    @GetMapping("/get-deduction-by-id/{deductionId}")
    @Operation(summary = "Get HumanResourcePayrollDeduction by id")
    public HumanResourcePayrollDeduction getDeduction(@PathVariable Long deductionId) {
        return deductionService.findById(deductionId);
    }

    @DeleteMapping("/soft-delete-deduction/{deductionId}")
    @Operation(summary = "Delete deduction")
    public void softDelete(@PathVariable long deductionId) {
        deductionService.pseudoDelete(deductionId);
    }

    @DeleteMapping("/delete-vacant/{deductionId}")
    @Operation(summary = "Permanently Delete deductions")
    public void delete(@PathVariable long deductionId) {
        deductionService.delete(deductionId);
    }

}
