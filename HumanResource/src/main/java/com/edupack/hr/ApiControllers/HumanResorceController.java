package com.edupack.hr.ApiControllers;

import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.hr.context.services.Create.CreateEmployeeCommand;
import com.edupack.hr.context.services.HumanResourceEmployeeService;
import com.edupack.hr.context.services.Update.UpdateEmployeeCommand;
import com.edupack.commons.exceptions.AccessDeniedException;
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
@Api(tags = "Human Resource Employee")
@RequestMapping("/v1/hr/employee")
public class HumanResorceController {
    /* Created by knowhow on 8/11/2022 */

    private final  HumanResourceEmployeeService humanResourceEmployeeService;


    public HumanResorceController(HumanResourceEmployeeService humanResourceEmployeeService){
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @PostMapping("/create")
    @ApiOperation("Create Employee")
    public HumanResourceEmployee createEmployee(@RequestBody CreateEmployeeCommand createEmployeeCommand) {
        return humanResourceEmployeeService.create(createEmployeeCommand);
    }

    @PutMapping("/update/{employeeId}")
    @ApiOperation("Update Employee Admin")
    public HumanResourceEmployee updateEmployee(@RequestBody UpdateEmployeeCommand updateEmployeeCommand, @PathVariable long employeeId) {
        updateEmployeeCommand.setId(employeeId);
        return humanResourceEmployeeService.update(updateEmployeeCommand);
    }

    @PatchMapping("/employee/{employeeId}")
    @ApiOperation("Disable or Enable Employee")
    public HumanResourceEmployee changeEmployeeStatus(@RequestParam boolean status, @PathVariable long employeeId) {
        return humanResourceEmployeeService.changeEmployeeStatus(employeeId, status);
    }

    @PostMapping("/my-account")
    @ApiOperation("Update My Employee Account")
    public HumanResourceEmployee updateMyEmployeeAccount(@RequestBody UpdateEmployeeCommand updateEmployeeCommand, Principal principal) {
        if (isNull(principal)) {
            throw new AccessDeniedException("Only logged in person can perform this task");
        }
        updateEmployeeCommand.setEcnumber(principal.getName());
        return humanResourceEmployeeService.updateMyAccount(updateEmployeeCommand);
    }

    @GetMapping("/all")
    @ApiOperation("Get All Employees")
    public Collection getAllEmployees() {
        return humanResourceEmployeeService.findAll();
    }

    @GetMapping("/{employeeId}")
    @ApiOperation("Get one Employee")
    public HumanResourceEmployee getOneById(@PathVariable long employeeId) {
        return (HumanResourceEmployee) humanResourceEmployeeService.findById(employeeId);
    }

    @GetMapping("/employees")
    @ApiOperation("Get All Paginated Employees")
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
    @ApiOperation("Get Employee Profile")
    public HumanResourceEmployee getProfile(Principal principal) {
        return humanResourceEmployeeService.findEmployee(0, principal.getName(), null);
    }


}
 