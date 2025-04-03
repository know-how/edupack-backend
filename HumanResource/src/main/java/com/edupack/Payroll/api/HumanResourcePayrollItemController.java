package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollItem;
import com.edupack.Payroll.context.services.HumanResourcePayrollItemService;
import com.edupack.Payroll.context.services.commands.CreatePayrollItem;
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

}
