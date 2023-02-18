package com.edupack.hr.ApiControllers;

import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.hr.context.models.HumanResourceEmployeeBank;
import com.edupack.hr.context.models.HumanResourceEmployeeDependant;
import com.edupack.hr.context.services.Create.CreateEmployeeDependant;
import com.edupack.hr.context.services.HumanResourceEmployeeDependantService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 15/11/2022
 */
@RestController
@Api(tags = "Human Resource employee depandant details")
@RequestMapping("/v1/hr/employee")
public class EmployeeDepandantController {
    /* Created by knowhow on 15/11/2022 */
    private final HumanResourceEmployeeDependantService humanResourceEmployeeDependantService;

    public EmployeeDepandantController(HumanResourceEmployeeDependantService humanResourceEmployeeDependantService) {
        this.humanResourceEmployeeDependantService = humanResourceEmployeeDependantService;
    }

    @PostMapping("/employee-dependant/create")
    @ApiOperation("Create Employee dependant details")
    public HumanResourceEmployeeDependant createDependant(@RequestBody CreateEmployeeDependant createEmployeeDependant) {
        return humanResourceEmployeeDependantService.create(createEmployeeDependant);
    }

    @PutMapping("/update-employee-dependand/{dependantId}")
    @ApiOperation("Update Employee dependant details")
    public HumanResourceEmployeeDependant updateDependant(@RequestBody CreateEmployeeDependant updateDependantContext, @PathVariable long dependantId) {
        updateDependantContext.setId(dependantId);
        return humanResourceEmployeeDependantService.update(updateDependantContext);
    }

    @GetMapping("/all-employee-dependant/{employeeId}")
    @ApiOperation("Get all Employee Dependencies details")
    public Collection<HumanResourceEmployeeDependant> getAllEmployeesDependancies (@PathVariable HumanResourceEmployee employeeId){
        return humanResourceEmployeeDependantService.findEmployeeDependencies(employeeId);
    }

    @GetMapping("/get-by_id-employee-dependant/{dependantId}")
    @ApiOperation("Get employee dependat by id")
    public HumanResourceEmployeeDependant getDependant(@PathVariable long dependantId) {
        return humanResourceEmployeeDependantService.findById(dependantId);
    }

    @PostMapping("/delete-employee-dependant/{dependantId}")
    @ApiOperation("Delete employee dependant")
    public HumanResourceEmployeeDependant delete(@PathVariable long dependantId) {
        humanResourceEmployeeDependantService.delete(dependantId);
        return null;
    }
}
 