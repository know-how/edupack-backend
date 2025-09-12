package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayComponent;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.Payroll.context.services.HumanResourcePayrollPayComponentService;
import com.edupack.Payroll.context.services.commands.CreatePayComponent;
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
public class HumanResourcePayrollPayComponentController {

    private final HumanResourcePayrollPayComponentService humanResourcePayrollPayComponentService;
    public HumanResourcePayrollPayComponentController(HumanResourcePayrollPayComponentService humanResourcePayrollPayComponentService) {
        this.humanResourcePayrollPayComponentService = humanResourcePayrollPayComponentService;
    }

    @PostMapping("/create-pay-component")
    @Operation(summary = "Create Pay Component")
    public HumanResourcePayrollPayComponent createPayComponent(@RequestBody CreatePayComponent createPayComponent) {
        return humanResourcePayrollPayComponentService.create(createPayComponent);
    }

    @PutMapping("/update-pay-component/{payComponentId}")
    @Operation(summary = "Update Pay Component")
    public HumanResourcePayrollPayComponent updatePayComponent(@RequestBody CreatePayComponent updatePayComponentContext, @PathVariable Long payComponentId) {
        updatePayComponentContext.setId(payComponentId);
        return humanResourcePayrollPayComponentService.update(updatePayComponentContext);
    }

    @GetMapping("/all-pay-components")
    @Operation(summary = "Get All Pay Components")
    public Collection<HumanResourcePayrollPayComponent> getAllPayComponent() {
        return humanResourcePayrollPayComponentService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-pay-components-pageable")
    @Operation(summary = "Get All Pay components Pageable")
    public Page<HumanResourcePayrollPayComponent> getAllPageableComponents(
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
        return  humanResourcePayrollPayComponentService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Pay Component")
    @GetMapping("/activate-pay-component/{payComponentId}/{status}")
    public HumanResourcePayrollPayComponent activatePayComponent(
            @PathVariable("payComponentId") Long payComponentId,
            @PathVariable("status") boolean status) {
        return humanResourcePayrollPayComponentService.activateOrDeactivate(payComponentId, status);
    }

    @GetMapping("/get-pay-component-by-id/{payComponentId}")
    @Operation(summary = "Get Pay Component by id")
    public HumanResourcePayrollPayComponent getPayComponent(@PathVariable Long payComponentId) {
        return humanResourcePayrollPayComponentService.findById(payComponentId);
    }

    @DeleteMapping("/delete-pay-component/{payComponentId}")
    @Operation(summary = "Delete pay component by id")
    public void delete(@PathVariable Long payComponentId){
        humanResourcePayrollPayComponentService.delete(payComponentId);
    }

    @DeleteMapping("/soft-delete-payroll-component/{payComponentId}")
    @ApiOperation("Delete Payroll pay component")
    public void softDelete(@PathVariable long payComponentId) {
        humanResourcePayrollPayComponentService.pseudoDelete(payComponentId);
    }

}
