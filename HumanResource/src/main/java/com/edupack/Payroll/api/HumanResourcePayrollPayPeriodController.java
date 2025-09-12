package com.edupack.Payroll.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayRate;
import com.edupack.Payroll.context.services.HumanResourcePayrollPayPeriodService;
import com.edupack.Payroll.context.services.commands.CreatePayPeriod;
import io.swagger.annotations.ApiOperation;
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

    @GetMapping("/get-pay-period-by-id/{payPeriodId}")
    @Operation(summary = "Get Pay Period by id")
    public HumanResourcePayrollPayPeriod getPayRate(@PathVariable Long payPeriodId) {
        return humanResourcePayrollPayPeriodService.findById(payPeriodId);
    }

    @GetMapping("/all-pay-periods-pageable")
    @Operation(summary = "Get All Pay Periods Pageable")
    public Page<HumanResourcePayrollPayPeriod> getAllPageableTypes(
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
        return  humanResourcePayrollPayPeriodService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Pay Period")
    @GetMapping("/activate-pay-period/{payPeriodId}/{status}")
    public HumanResourcePayrollPayPeriod activatePayPeriod(
            @PathVariable("payPeriodId") Long payPeriodId,
            @PathVariable("status") boolean status) {
        return humanResourcePayrollPayPeriodService.activateOrDeactivate(payPeriodId, status);
    }

    @DeleteMapping("/delete-pay-period/{payPeriodId}")
    @ApiOperation("Permanently Delete pay period")
    public void delete(@PathVariable long payPeriodId) {
        humanResourcePayrollPayPeriodService.delete(payPeriodId);
    }

    @DeleteMapping("/soft-delete-payroll/{payPeriodId}")
    @ApiOperation("Delete Payroll pay period")
    public void softDelete(@PathVariable long payPeriodId) {
        humanResourcePayrollPayPeriodService.pseudoDelete(payPeriodId);
    }

}
