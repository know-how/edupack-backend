package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayRate;
import com.edupack.Payroll.context.services.HumanResourcePayrollPayRateService;
import com.edupack.Payroll.context.services.commands.CreatePayRate;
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
public class HumanResourcePayrollPayRateController {
    private final HumanResourcePayrollPayRateService humanResourcePayrollPayRateService;
    public HumanResourcePayrollPayRateController(HumanResourcePayrollPayRateService humanResourcePayrollPayRateService) {
        this.humanResourcePayrollPayRateService = humanResourcePayrollPayRateService;
    }
    @PostMapping("/create-pay-rate")
    @Operation(summary = "Create Pay Rate")
    public HumanResourcePayrollPayRate createPayRate(@RequestBody CreatePayRate createPayRate) {
        return humanResourcePayrollPayRateService.create(createPayRate);
    }
    @PutMapping("/update-pay-rate/{payRateId}")
    @Operation(summary = "Update Pay Rate")
    public HumanResourcePayrollPayRate updatePayRate(@RequestBody CreatePayRate updatePayRateContext, @PathVariable Long payRateId) {
        updatePayRateContext.setId(payRateId);
        return humanResourcePayrollPayRateService.update(updatePayRateContext);
    }
    @GetMapping("/all-pay-rates")
    @Operation(summary = "Get All Pay Rates")
    public Collection<HumanResourcePayrollPayRate> getAllPayRate() {
        return humanResourcePayrollPayRateService.findAllAndDeletedIsFalse();
    }
    @Operation(summary = "Activate/Deactivate Pay Rate")
    @GetMapping("/activate-pay-rate/{payRateId}/{status}")
    public HumanResourcePayrollPayRate activatePayRate(
            @PathVariable("payRateId") Long payRateId,
            @PathVariable("status") boolean status) {
        return humanResourcePayrollPayRateService.activateOrDeactivate(payRateId, status);
    }
    @GetMapping("/get-pay-rate-by-id/{payRateId}")
    @Operation(summary = "Get Pay Rate by id")
    public HumanResourcePayrollPayRate getPayRate(@PathVariable Long payRateId) {
        return humanResourcePayrollPayRateService.findById(payRateId);
    }
    @DeleteMapping("/delete-pay-rate/{payRateId}")
    @Operation(summary = "Delete pay rate by id")
    public void delete(@PathVariable Long payRateId){
        humanResourcePayrollPayRateService.delete(payRateId);
    }

}
