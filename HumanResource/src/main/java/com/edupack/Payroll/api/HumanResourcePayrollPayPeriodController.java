package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.Payroll.context.services.HumanResourcePayrollPayPeriodService;
import com.edupack.Payroll.context.services.commands.CreatePayPeriod;
import io.swagger.annotations.ApiOperation;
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
public class HumanResourcePayrollPayPeriodController {
    private final HumanResourcePayrollPayPeriodService humanResourcePayrollPayPeriodService;
    public HumanResourcePayrollPayPeriodController(HumanResourcePayrollPayPeriodService humanResourcePayrollPayPeriodService) {
        this.humanResourcePayrollPayPeriodService = humanResourcePayrollPayPeriodService;
    }

    @PostMapping("/create-pay-period")
    @Operation(summary = "Create Pay Period")
    public HumanResourcePayrollPayPeriod createPayPeriod(@RequestBody CreatePayPeriod createPayPeriod) {
        return humanResourcePayrollPayPeriodService.create(createPayPeriod);
    }

    @PutMapping("/update-pay-period/{payPeriodId}")
    @Operation(summary = "Update Pay Period")
    public HumanResourcePayrollPayPeriod updatePayPeriod(@RequestBody CreatePayPeriod updatePayPeriodContext, @PathVariable Long payPeriodId) {
        updatePayPeriodContext.setId(payPeriodId);
        return humanResourcePayrollPayPeriodService.update(updatePayPeriodContext);
    }

    @GetMapping("/all-pay-periods")
    @Operation(summary = "Get All Pay Periods")
    public Collection<HumanResourcePayrollPayPeriod> getAllPayPeriod() {
        return humanResourcePayrollPayPeriodService.findAllAndDeletedIsFalse();
    }

    @DeleteMapping("/delete-pay-period/{payrollId}")
    @ApiOperation("Permanently Delete pay period")
    public HumanResourcePayrollPayPeriod delete(@PathVariable long payPeriodId) {
        humanResourcePayrollPayPeriodService.delete(payPeriodId);
        return null;
    }

    @DeleteMapping("/soft-delete-payroll/{payPeriodId}")
    @ApiOperation("Delete Payroll pay period")
    public HumanResourcePayrollPayPeriod softDelete(@PathVariable long payPeriodId) {
        humanResourcePayrollPayPeriodService.pseudoDelete(payPeriodId);
        return null;
    }

}
