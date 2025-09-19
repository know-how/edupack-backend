package com.edupack.Payroll.api;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Payroll.context.services.HumanResourcePayrollDeductionService;
import com.edupack.Payroll.context.services.commands.BatchEmployee;
import com.edupack.Payroll.context.services.commands.BatchEmployeeResponse;
import com.edupack.Payroll.context.services.commands.CreatePayrollDeduction;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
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
public class HumanResourcePayrollDeductionController {
    private final HumanResourcePayrollDeductionService deductionService;
    public HumanResourcePayrollDeductionController(HumanResourcePayrollDeductionService deductionService) {
        this.deductionService = deductionService;
    }

    @PostMapping("/create-deduction")
    @Operation(summary = "Create HumanResourcePayrollDeduction")
    public HumanResourcePayrollDeduction createDeduction(@RequestBody CreatePayrollDeduction createDeduction) {
        return  deductionService.create(createDeduction);
    }

    @PostMapping("/batch-add-deduction-employees")
    @Operation(summary = "Add Batch Employees to Deductions")
    public void addBatchDeductionEmployee(@RequestBody BatchEmployee batchEmployee) {
        deductionService.createBatchEmployee(batchEmployee);
    }

    @PostMapping("/batch-remove-deduction-employees")
    @Operation(summary = "Remove Batch Employees to Deductions")
    public void removeBatchDeductionEmployee(@RequestBody BatchEmployee batchEmployee) {
        System.out.println("Remove Batch Employees to Deductions: "+ batchEmployee);
        deductionService.removeBatchEmployee(batchEmployee.getPayComponentId(), batchEmployee.getEmployeeIds());
    }

    @PutMapping("/update-deduction/{deductionId}")
    @Operation(summary = "Update HumanResourcePayrollDeduction")
    public HumanResourcePayrollDeduction updateDeduction(@RequestBody CreatePayrollDeduction updateDeductionContext, @PathVariable Long deductionId) {
        updateDeductionContext.setId(deductionId);
        return deductionService.update(updateDeductionContext);
    }
    
    @GetMapping("/all-deductions-employees-by-component/{componentId}")
    @Operation(summary = "Get All Deductions Assigned Employees")
    public Collection<HumanResourceEmployee> getAllDeductionEmployees(@PathVariable Long componentId) {
        return deductionService.getEmployeesByPayComponent(componentId);
    }

    @GetMapping("/all-deductions-by")
    @Operation(summary = "Get All Deductions")
    public Collection<HumanResourcePayrollDeduction> getAllDeduction() {
        return deductionService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-payroll-deductions-pageable")
    @Operation(summary = "Get All Deductions Pageable")
    @ListenForAction(module = "Payroll", action = "Get All Deductions Pageable")
    public Page<HumanResourcePayrollDeduction> getAllPageable(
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
        return  deductionService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }
    
    @GetMapping("/get-deduction-by-id/{deductionId}")
    @Operation(summary = "Get HumanResourcePayrollDeduction by id")
    public HumanResourcePayrollDeduction getDeduction(@PathVariable Long deductionId) {
        return deductionService.findById(deductionId);
    }

    @GetMapping("/get-deduction-by-component-and-employee/{componentId}/{employeeId}")
    @Operation(summary = "Get HumanResourcePayrollDeduction by employee")
    public HumanResourcePayrollDeduction getDeductionByEmployeeAndComponent(@PathVariable Long componentId, @PathVariable Long employeeId) {
        return deductionService.getByEmployeeAndComponent(componentId, employeeId);
    }

    @DeleteMapping("/soft-delete-deduction/{deductionId}")
    @Operation(summary = "Delete deduction")
    public void softDelete(@PathVariable long deductionId) {
        deductionService.pseudoDelete(deductionId);
    }

    @DeleteMapping("/delete-vacant/{deductionId}")
    @Operation(summary = "Permanently Delete deductions")
    public void delete(@PathVariable long deductionId) {
        deductionService.delete(deductionId);
    }

}
