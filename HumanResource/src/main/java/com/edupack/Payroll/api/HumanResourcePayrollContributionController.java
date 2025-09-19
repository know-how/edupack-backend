package com.edupack.Payroll.api;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.Models.HumanResourcePayrollContribution;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayRate;
import com.edupack.Payroll.context.services.HumanResourcePayrollContributionService;
import com.edupack.Payroll.context.services.commands.BatchEmployee;
import com.edupack.Payroll.context.services.commands.BatchEmployeeResponse;
import com.edupack.Payroll.context.services.commands.CreateContribution;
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
public class HumanResourcePayrollContributionController {
    private final HumanResourcePayrollContributionService contributionService;
    public HumanResourcePayrollContributionController(HumanResourcePayrollContributionService contributionService) {
        this.contributionService = contributionService;
    }
    
    @PostMapping("/create-contribution")
    @Operation(summary = "Create HumanResourcePayrollContribution")
    public HumanResourcePayrollContribution createContribution(@RequestBody CreateContribution createContribution) {
        return contributionService.create(createContribution);
    }

    @PostMapping("/batch-add-contribution-employees")
    @Operation(summary = "Add Batch Employees to Deductions")
    public void addBatchDeductionEmployee(@RequestBody BatchEmployee batchEmployee) {
        contributionService.createBatchEmployee(batchEmployee);
    }

    @PostMapping("/batch-remove-contribution-employees")
    @Operation(summary = "Remove Batch Employees to Contributions")
    public void removeBatchContributionEmployee(@RequestBody BatchEmployee batchEmployee) {
        contributionService.removeBatchEmployee(batchEmployee.getPayComponentId(), batchEmployee.getEmployeeIds());
    }

    @PutMapping("/update-contribution/{contributionId}")
    @Operation(summary = "Update HumanResourcePayrollContribution")
    public HumanResourcePayrollContribution updateContribution(@RequestBody CreateContribution updateContributionContext, @PathVariable Long contributionId) {
        updateContributionContext.setId(contributionId);
        return contributionService.update(updateContributionContext);
    }
    @GetMapping("/all-contributions")
    @Operation(summary = "Get All Contributions")
    public Collection<HumanResourcePayrollContribution> getAllContribution() {
        return contributionService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-contribution-employees-by-component/{componentId}")
    @Operation(summary = "Get All Contribution Assigned Employees")
    public Collection<HumanResourceEmployee> getAllDeductionEmployees(@PathVariable Long componentId) {
        return contributionService.getEmployeesByPayComponent(componentId);
    }

    @GetMapping("/all-payroll-contributions-pageable")
    @Operation(summary = "Get All Contributions Pageable")
    @ListenForAction(module = "Payroll", action = "Get All Contributions Pageable")
    public Page<HumanResourcePayrollContribution> getAllPageable(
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
        return  contributionService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/get-contribution-by-id/{contributionId}")
    @Operation(summary = "Get HumanResourcePayrollContribution by id")
    public HumanResourcePayrollContribution getContribution(@PathVariable Long contributionId) {
        return contributionService.findById(contributionId);
    }

    @GetMapping("/get-contribution-by-component-and-employee/{componentId}/{employeeId}")
    @Operation(summary = "Get HumanResourcePayrollContribution by employee")
    public HumanResourcePayrollContribution getContributionByEmployeeAndComponent(@PathVariable Long componentId, @PathVariable Long employeeId) {
        return contributionService.getByEmployeeAndComponent(componentId, employeeId);
    }

    @DeleteMapping("/soft-delete-contribution/{payRateId}")
    @Operation(summary = "Delete pay rate by id")
    @ListenForAction(module = "Payroll", action = "Soft Delete Contribution")
    public void softDelete(@PathVariable Long payRateId){
        contributionService.pseudoDelete(payRateId);
    }

    @DeleteMapping("/delete-contribution/{contributionId}")
    @Operation(summary = "Delete contribution by id")
    public void delete(@PathVariable Long contributionId){
        contributionService.delete(contributionId);
    }

}
