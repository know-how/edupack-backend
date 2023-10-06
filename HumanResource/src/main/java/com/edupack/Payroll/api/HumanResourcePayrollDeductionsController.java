package com.edupack.Payroll.api;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Payroll.context.services.HumanResourcePayrollDeductionService;
import com.edupack.Payroll.context.services.commands.CreatePayrollDeduction;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.api
 * @Date 28/09/2023
 */
@RestController
@Api(tags = "Human Resource Payroll")
@RequestMapping("/v1/hr/payroll")
public class HumanResourcePayrollDeductionsController {
    private final HumanResourcePayrollDeductionService humanResourcePayrollDeductionsService;

    public HumanResourcePayrollDeductionsController(HumanResourcePayrollDeductionService humanResourcePayrollDeductionsService) {
        this.humanResourcePayrollDeductionsService = humanResourcePayrollDeductionsService;
    }

    @PostMapping("/create-deduction")
    @ApiOperation("Create Payroll Deduction")
    public HumanResourcePayrollDeduction createDeduction(@RequestBody CreatePayrollDeduction createPayrollDeductions){
        return humanResourcePayrollDeductionsService.create(createPayrollDeductions);
    }

    @PutMapping ("/update-deduction/{deductionId}")
    @ApiOperation("Update Payroll Deduction")
    public HumanResourcePayrollDeduction updateDeduction(@RequestBody CreatePayrollDeduction updatePayrollDeductions, @PathVariable long deductionId){
        updatePayrollDeductions.setId(deductionId);
        return humanResourcePayrollDeductionsService.create(updatePayrollDeductions);
    }

    @GetMapping("/all-payroll-deduction")
    @ApiOperation("Get all Payroll Deductions")
    public Collection<HumanResourcePayrollDeduction> getAllDeduction(){
        return humanResourcePayrollDeductionsService.findAll();
    }

    @DeleteMapping("/delete-deduction/{deductionId}")
    @ApiOperation("Permanently Delete department")
    public HumanResourceDepartment delete(@PathVariable long deductionId) {
        humanResourcePayrollDeductionsService.delete(deductionId);
        return null;
    }

    @DeleteMapping("/soft-delete-deduction/{deductionId}")
    @ApiOperation("Delete Deduction")
    public HumanResourcePayrollDeduction softDelete(@PathVariable long deductionId) {
        humanResourcePayrollDeductionsService.pseudoDelete(deductionId);
        return null;
    }
}
