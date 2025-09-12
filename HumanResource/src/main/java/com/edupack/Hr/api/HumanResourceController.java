package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.services.commands.CreateEmployeeCommand;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayRate;
import com.edupack.commons.exceptions.AccessDeniedException;
import com.edupack.internalaudit.ListenersAnnotation.ListenForAction;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Collection;
import java.util.Map;

import static java.util.Objects.isNull;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.settings.Controllers
 * @Date 8/11/2022
 */
@RestController
@Tag(name = "Human Resource HR")
@RequestMapping("/v1/hr")
public class HumanResourceController {
    private final HumanResourceEmployeeService humanResourceEmployeeService;

    public HumanResourceController(HumanResourceEmployeeService humanResourceEmployeeService) {
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @PostMapping("/create-employee")
    @Operation(summary = "Create Employee")
    public HumanResourceEmployee createEmployee(@RequestBody CreateEmployeeCommand createEmployeeCommand) {
        return humanResourceEmployeeService.create(createEmployeeCommand);
    }

    @PutMapping("/update/{employeeId}")
    @Operation(summary = "Update Employee Admin")
    public HumanResourceEmployee updateEmployee(@RequestBody CreateEmployeeCommand updateEmployeeCommand, @PathVariable long employeeId) {
        updateEmployeeCommand.setId(employeeId);
        return humanResourceEmployeeService.update(updateEmployeeCommand);
    }

    @PatchMapping("/employee/{employeeId}")
    @Operation(summary = "Disable or Enable Employee")
    public HumanResourceEmployee changeEmployeeStatus(@RequestParam boolean status, @PathVariable long employeeId) {
        return humanResourceEmployeeService.changeEmployeeStatus(employeeId, status);
    }

    @PostMapping("/my-account")
    @Operation(summary = "Update My Employee Account")
    public HumanResourceEmployee updateMyEmployeeAccount(@RequestBody CreateEmployeeCommand updateEmployeeCommand, Principal principal) {
        if (isNull(principal)) {
            throw new AccessDeniedException("Only logged in person can perform this task");
        }
        updateEmployeeCommand.setEcnumber(principal.getName());
        return humanResourceEmployeeService.updateMyAccount(updateEmployeeCommand);
    }

    @GetMapping("/get-all-employees")
    @Operation(summary = "Get All Employees")
    public Collection<HumanResourceEmployee> getAllEmployees() {
        return humanResourceEmployeeService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/get-employee-by-id/{employeeId}")
    @Operation(summary = "Get One Employee")
    public HumanResourceEmployee getEmployeeById(@PathVariable long employeeId) {
        return humanResourceEmployeeService.findById(employeeId);
    }

    @GetMapping("/employees/paginated")
    @Operation(summary = "Get All Paginated Employees")
    @ListenForAction(module = "Human Resource", action = "Get All Employees Pageable")
    public Page<HumanResourceEmployee> getAllPageableEmployees(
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
        return  humanResourceEmployeeService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/all-employees-pageable")
    public Page<HumanResourceEmployee> getAllPageable(
            Pageable pageable, // Spring automatically provides this from 'page', 'size', and 'sort' parameters
            @RequestParam(required = false) String searchQuery,
            @RequestParam Map<String, String> allRequestParams) { // Captures all other request parameters

        // Pass the generic filter map to the service. The service will handle the logic.
        return humanResourceEmployeeService.findAllDeep(pageable, searchQuery, allRequestParams);
    }

    @GetMapping("/profile")
    @Operation(summary = "Get Employee Profile")
    public HumanResourceEmployee getProfile(Principal principal) {
        return humanResourceEmployeeService.findEmployee(0, principal.getName(), null);
    }

    @DeleteMapping("/delete-employee/{employeeId}")
    @Operation(summary = "Permanently Delete Employee")
    public void deleteEmployee(@PathVariable long employeeId) {
        humanResourceEmployeeService.delete(employeeId);
    }

    @DeleteMapping("/soft-delete-employee/{employeeId}")
    @Operation(summary = "Soft Delete Employee")
    public void softDeleteEmployee(@PathVariable long employeeId) {
        humanResourceEmployeeService.pseudoDelete(employeeId);
    }
}