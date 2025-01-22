package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.services.commands.CreateEmployeeCommand;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.commons.exceptions.AccessDeniedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.val;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Collection;

import static java.util.Objects.isNull;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.com.edupack.settings.Controllers
 * @Date 8/11/2022
 */
@RestController
@Tag(name = "Human Resource HR")
@RequestMapping("/v1/hr")
public class HumanResorceController {
    /* Created by knowhow on 8/11/2022 */

    private final  HumanResourceEmployeeService humanResourceEmployeeService;


    public HumanResorceController(HumanResourceEmployeeService humanResourceEmployeeService){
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
    @Operation(summary = "Get one Employee")
    public HumanResourceEmployee getEmployeeById(@PathVariable long employeeId) {
        return humanResourceEmployeeService.findById(employeeId);
    }

    @GetMapping("/employeesby-pagenation")
    @Operation(summary = "Get All Paginated Employees")
    public Page getAllPaginatedEmployees(
            @RequestParam(value = "sort", required = false, defaultValue = "lastname") String sort,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(value = "order", required = false, defaultValue = "ASC") String direction,
            @RequestParam(name = "search", required = false) String search) {

        val pageable = PageRequest.of(page, size, Sort.Direction.fromString(direction), sort);
        return humanResourceEmployeeService.findAll(pageable, search);

    }

    @GetMapping("/profile")
    @Operation(summary = "Get Employee Profile")
    public HumanResourceEmployee getProfile(Principal principal) {
        return humanResourceEmployeeService.findEmployee(0, principal.getName(), null);
    }


}
 