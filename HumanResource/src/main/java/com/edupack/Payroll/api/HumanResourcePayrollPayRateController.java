package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayRate;
import com.edupack.Payroll.context.services.HumanResourcePayrollPayRateService;
import com.edupack.Payroll.context.services.commands.CreatePayRate;
import com.edupack.internalaudit.ListenersAnnotation.ListenForAction;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    @ListenForAction(module = "Payroll", action = "Create Pay Rate")
    public HumanResourcePayrollPayRate createPayRate(@RequestBody CreatePayRate createPayRate) {
        return humanResourcePayrollPayRateService.create(createPayRate);
    }
    @PutMapping("/update-pay-rate/{payRateId}")
    @Operation(summary = "Update Pay Rate")
    @ListenForAction(module = "Payroll", action = "Update Pay Rate")
    public HumanResourcePayrollPayRate updatePayRate(@RequestBody CreatePayRate updatePayRateContext, @PathVariable Long payRateId) {
        updatePayRateContext.setId(payRateId);
        return humanResourcePayrollPayRateService.update(updatePayRateContext);
    }

    @GetMapping("/all-payroll-pay-rate-pageable")
    @Operation(summary = "Get All Pay Rate Pageable")
    @ListenForAction(module = "Payroll", action = "Get All Pay Rate Pageable")
    public Page<HumanResourcePayrollPayRate> getAllPageableTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return  humanResourcePayrollPayRateService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/all-pay-rates")
    @Operation(summary = "Get All Pay Rates")
    @ListenForAction(module = "Payroll", action = "Get All Pay Rates")
    public Collection<HumanResourcePayrollPayRate> getAllPayRate() {
        return humanResourcePayrollPayRateService.findAllAndDeletedIsFalse();
    }
    @Operation(summary = "Activate/Deactivate Pay Rate")
    @GetMapping("/activate-pay-rate/{payRateId}/{status}")
    @ListenForAction(module = "Payroll", action = "Activate/Deactivate Pay Rate")
    public HumanResourcePayrollPayRate activatePayRate(
            @PathVariable("payRateId") Long payRateId,
            @PathVariable("status") boolean status) {
        return humanResourcePayrollPayRateService.activateOrDeactivate(payRateId, status);
    }

    @GetMapping("/get-pay-rate-by-id/{payRateId}")
    @Operation(summary = "Get Pay Rate by id")
    @ListenForAction(module = "Payroll", action = "Get Pay Rate by ID")
    public HumanResourcePayrollPayRate getPayRate(@PathVariable Long payRateId) {
        return humanResourcePayrollPayRateService.findById(payRateId);
    }
    @DeleteMapping("/delete-pay-rate/{payRateId}")
    @Operation(summary = "Delete pay rate by id")
    @ListenForAction(module = "Payroll", action = "Delete Pay Rate")
    public void delete(@PathVariable Long payRateId){
        humanResourcePayrollPayRateService.delete(payRateId);
    }

    @DeleteMapping("/soft-delete-pay-rate/{payRateId}")
    @Operation(summary = "Delete pay rate by id")
    @ListenForAction(module = "Payroll", action = "Soft Delete Pay Rate")
    public void softDelete(@PathVariable Long payRateId){
        humanResourcePayrollPayRateService.pseudoDelete(payRateId);
    }

}