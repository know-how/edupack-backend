package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.Payroll.context.services.HumanResourcePayrollService;
import com.edupack.Payroll.context.services.commands.CreatePayroll;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.HumanResourcePayroll.api
 * @Date 28/09/2023
 */
@RestController
@Tag(name = "Human Resource Payroll")
@RequestMapping("/v1/hr/payroll")
public class HumanResourcePayrollController {
    private final HumanResourcePayrollService humanResourcePayrollService;
    public HumanResourcePayrollController(HumanResourcePayrollService humanResourcePayrollService) {
        this.humanResourcePayrollService = humanResourcePayrollService;
    }
    @PostMapping("/create-payroll")
    @Operation(summary = "Create HumanResourcePayroll")
    public HumanResourcePayroll createPayroll(@RequestBody CreatePayroll createPayroll) {
        return humanResourcePayrollService.create(createPayroll);
    }
    @PutMapping("/update-payroll/{payrollId}")
    @Operation(summary = "Update HumanResourcePayroll")
    public HumanResourcePayroll updatePayroll(@RequestBody CreatePayroll updatePayrollContext, @PathVariable Long payrollId) {
        updatePayrollContext.setId(payrollId);
        return humanResourcePayrollService.update(updatePayrollContext);
    }
    
    @GetMapping("/all-payrolls")
    @Operation(summary = "Get All Payrolls")
    public Collection<HumanResourcePayroll> getAllPayroll() {
        return  humanResourcePayrollService.findAllAndDeletedIsFalse();
    }
    
    @Operation(summary = "Activate/Deactivate HumanResourcePayroll")
    @GetMapping("/activate-payroll/{payrollId}/{status}")
    public HumanResourcePayroll activatePayroll(
            @PathVariable("payrollId") Long payrollId,
            @PathVariable("status") boolean status) {
        return humanResourcePayrollService.activateOrDeactivate(payrollId, status);
    }
    
    @GetMapping("/get-payroll-by-id/{payrollId}")
    @Operation(summary = "Get HumanResourcePayroll by id")
    public HumanResourcePayroll getPayroll(@PathVariable Long payrollId) {
        return humanResourcePayrollService.findById(payrollId);
    }
    
    @DeleteMapping("/delete-payroll/{payrollId}")
    @Operation(summary = "Delete payroll by id")
    public void delete(@PathVariable Long payrollId){
        humanResourcePayrollService.delete(payrollId);
    }

}
