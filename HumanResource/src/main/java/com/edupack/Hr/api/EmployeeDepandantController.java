package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeDependant;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.Hr.context.services.commands.CreateEmployeeDependant;
import com.edupack.Hr.context.services.HumanResourceEmployeeDependantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 15/11/2022
 */
@RestController
@Tag(name = "Human Resource Employee Dependant Details")
@RequestMapping("/v1/hr")
public class EmployeeDepandantController {
    private final HumanResourceEmployeeDependantService humanResourceEmployeeDependantService;
    private final HumanResourceEmployeeService humanResourceEmployeeService;

    public EmployeeDepandantController(HumanResourceEmployeeDependantService humanResourceEmployeeDependantService, HumanResourceEmployeeService humanResourceEmployeeService) {
        this.humanResourceEmployeeDependantService = humanResourceEmployeeDependantService;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @PostMapping("/employee-dependant/create")
    @Operation(summary = "Create Employee Dependant Details")
    public HumanResourceEmployeeDependant createDependant(@RequestBody CreateEmployeeDependant createEmployeeDependant) {
        return humanResourceEmployeeDependantService.create(createEmployeeDependant);
    }

    @PutMapping("/update-employee-dependant/{dependantId}")
    @Operation(summary = "Update Employee Dependant Details")
    public HumanResourceEmployeeDependant updateDependant(@RequestBody CreateEmployeeDependant updateDependantContext, @PathVariable long dependantId) {
        updateDependantContext.setId(dependantId);
        return humanResourceEmployeeDependantService.update(updateDependantContext);
    }

    @GetMapping("/all-employee-dependants/{employeeId}")
    @Operation(summary = "Get All Employee Dependants")
    public Collection<HumanResourceEmployeeDependant> getAllEmployeesDependants(@PathVariable Long employeeId) {
        HumanResourceEmployee employee = humanResourceEmployeeService.findById (employeeId);
        return humanResourceEmployeeDependantService.findEmployeeDependencies(employee);
    }

    @GetMapping("/all-employee-dependants-pageable/{employeeId}")
    @Operation(summary = "Get All Employee Dependants Pageable")
    public Page<HumanResourceEmployeeDependant> getAllEmployeesDependantsPageable(
            @PathVariable Long employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {

        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        if (sort.length > 2) {
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i + 1]), sort[i]));
            }
        }
        Pageable pageable = PageRequest.of(page, size, sorting);
        return humanResourceEmployeeDependantService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/get-by-id-employee-dependant/{dependantId}")
    @Operation(summary = "Get Employee Dependant by ID")
    public HumanResourceEmployeeDependant getDependant(@PathVariable long dependantId) {
        return humanResourceEmployeeDependantService.findById(dependantId);
    }

    @DeleteMapping("/delete-employee-dependant/{dependantId}")
    @Operation(summary = "Permanently Delete Employee Dependant")
    public void delete(@PathVariable long dependantId) {
        humanResourceEmployeeDependantService.delete(dependantId);
    }

    @DeleteMapping("/soft-delete-employee-dependant/{dependantId}")
    @Operation(summary = "Soft Delete Employee Dependant")
    public void softDelete(@PathVariable long dependantId) {
        humanResourceEmployeeDependantService.pseudoDelete(dependantId);
    }
}