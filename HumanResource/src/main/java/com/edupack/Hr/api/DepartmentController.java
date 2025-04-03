package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Hr.context.Models.HumanResourceEmployeeGrade;
import com.edupack.Hr.context.services.commands.CreateDepartment;
import com.edupack.Hr.context.services.HumanResourceDepartmentService;
import com.edupack.internalaudit.ListenersAnnotation.ListenForAction;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 14/11/2022
 */
@RestController
@Tag(name = "Human Resource HR")
@RequestMapping("/v1/hr/")
public class DepartmentController {
    /* Created by knowhow on 14/11/2022 */
    
    private final HumanResourceDepartmentService humanResourceDepartmentService;

    public DepartmentController(HumanResourceDepartmentService humanResourceDepartmentService) {
        this.humanResourceDepartmentService = humanResourceDepartmentService;
    }

    @PostMapping("/create-department")
    @Operation(summary = "Create Department")
    @ListenForAction(value = "/v1/hr/department/create-department", module = "Human Resource Management",action = "Creating Department")
    public HumanResourceDepartment createDepartment(@RequestBody CreateDepartment createDepartment) {
        return humanResourceDepartmentService.create(createDepartment);
    }

    @PutMapping("/update-department/{departmentId}")
    @Operation(summary = "Update Department")
    @ListenForAction(value = "/v1/hr/department/update-department", module = "Human Resource Management",action = "Update Department")
    public HumanResourceDepartment updateDepartment(@RequestBody CreateDepartment updateDepartmentContext, @PathVariable long departmentId) {
        updateDepartmentContext.setId(departmentId);
        return humanResourceDepartmentService.update(updateDepartmentContext);
    }

    @GetMapping("/all-department")
    @Operation(summary = "Get all department")
    @ListenForAction(value = "/v1/hr/department/all-department", module = "Human Resource Management",action = "Get All Departments")
    public Collection<HumanResourceDepartment> getAllDepartment (){
        return humanResourceDepartmentService.findAllAndDeletedIsFalse();
    }

    @Operation(summary = "Activate/Deactivate Department")
    @GetMapping("/activate-department/{departmentId}/{status}")
    public HumanResourceDepartment activateDepartment(
            @PathVariable("departmentId") Long departmentId,
            @PathVariable("status") boolean status) {
        return humanResourceDepartmentService.activateOrDeactivate(departmentId, status);
    }

    @GetMapping("/get-department-by-id/{departmentId}")
    @Operation(summary = "Get department by id")
    public HumanResourceDepartment getDepartment(@PathVariable long departmentId) {
        return humanResourceDepartmentService.findById(departmentId);
    }

    @DeleteMapping("/delete-department/{departmentId}")
    @Operation(summary = "Permanently Delete department")
    public HumanResourceDepartment delete(@PathVariable long departmentId) {
        humanResourceDepartmentService.delete(departmentId);
        return null;
    }

    @DeleteMapping("/soft-delete-department/{departmentId}")
    @Operation(summary = "Delete department")
    public HumanResourceDepartment softDelete(@PathVariable long departmentId) {
        humanResourceDepartmentService.pseudoDelete(departmentId);
        return null;
    }
}
 