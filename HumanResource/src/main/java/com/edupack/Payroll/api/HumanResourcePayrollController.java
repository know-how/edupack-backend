package com.edupack.Payroll.api;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.Payroll.context.services.HumanResourcePayrollService;
import com.edupack.Payroll.context.services.commands.CreatePayroll;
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
public class HumanResourcePayrollController {
    private final HumanResourcePayrollService humanResourcePayrollService;

    public HumanResourcePayrollController(HumanResourcePayrollService humanResourcePayrollService) {
        this.humanResourcePayrollService = humanResourcePayrollService;
    }

    @PutMapping("/update-payroll/{payrollId}")
    @ApiOperation("Update Payroll Deduction")
    public HumanResourcePayroll updateDeduction(@RequestBody CreatePayroll updatePayroll, @PathVariable long payrollId){
        updatePayroll.setId(payrollId);
        return humanResourcePayrollService.create(updatePayroll);
    }

    @GetMapping("/all-payrolls")
    @ApiOperation("Get all Payrolls")
    public Collection<HumanResourcePayroll> getAllDeduction(){
        return humanResourcePayrollService.findAll();
    }

    @DeleteMapping("/delete-payroll/{payrollId}")
    @ApiOperation("Permanently Delete department")
    public HumanResourceDepartment delete(@PathVariable long payrollId) {
        humanResourcePayrollService.delete(payrollId);
        return null;
    }

    @DeleteMapping("/soft-delete-payroll/{payrollId}")
    @ApiOperation("Delete Payroll")
    public HumanResourcePayroll softDelete(@PathVariable long payrollId) {
        humanResourcePayrollService.pseudoDelete(payrollId);
        return null;
    }
}
