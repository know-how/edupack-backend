package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollItem;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.Payroll.context.services.HumanResourcePayrollItemService;
import com.edupack.Payroll.context.services.commands.CreatePayrollItem;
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
public class HumanResourcePayrollItemController {
    private final HumanResourcePayrollItemService humanResourcePayrollItemService;
    public HumanResourcePayrollItemController(HumanResourcePayrollItemService humanResourcePayrollItemService) {
        this.humanResourcePayrollItemService = humanResourcePayrollItemService;
    }
    @PostMapping("/create-payroll-item")
    @Operation(summary = "Create Payroll Item")
    public HumanResourcePayrollItem createPayrollItem(@RequestBody CreatePayrollItem createPayrollItem) {
        return humanResourcePayrollItemService.create(createPayrollItem);
    }
    @PutMapping("/update-payroll-item/{payrollItemId}")
    @Operation(summary = "Update Payroll Item")
    public HumanResourcePayrollItem updatePayrollItem(@RequestBody CreatePayrollItem updatePayrollItemContext, @PathVariable Long payrollItemId) {
        updatePayrollItemContext.setId(payrollItemId);
        return humanResourcePayrollItemService.update(updatePayrollItemContext);
    }
    @GetMapping("/all-payroll-items")
    @Operation(summary = "Get All Payroll Items")
    public Collection<HumanResourcePayrollItem> getAllPayrollItem() {
        return humanResourcePayrollItemService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-payroll-items-pageable")
    @Operation(summary = "Get All Pay Payroll Items Pageable")
    public Page<HumanResourcePayrollItem> getAllPageableTypes(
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
        return  humanResourcePayrollItemService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Payroll Item")
    @GetMapping("/activate-payroll-Item/{payrollItemId}/{status}")
    public HumanResourcePayrollItem activatePayrollItem(
            @PathVariable("payrollItemId") Long payrollItemId,
            @PathVariable("status") boolean status) {
        return humanResourcePayrollItemService.activateOrDeactivate(payrollItemId, status);
    }

    @GetMapping("/get-payroll-item-by-id/{payrollItemId}")
    @Operation(summary = "Get Payroll Item by id")
    public HumanResourcePayrollItem getPayrollItem(@PathVariable Long payrollItemId) {
        return humanResourcePayrollItemService.findById(payrollItemId);
    }
    @DeleteMapping("/delete-payroll-item/{payrollItemId}")
    @Operation(summary = "Delete payroll item by id")
    public void delete(@PathVariable Long payrollItemId){
        humanResourcePayrollItemService.delete(payrollItemId);
    }

    @DeleteMapping("/soft-delete-payroll-item/{payrollItemId}")
    @ApiOperation("Delete Payroll item")
    public void softDelete(@PathVariable long payrollItemId) {
        humanResourcePayrollItemService.pseudoDelete(payrollItemId);
    }

}
