package com.edupack.hr.ApiControllers;

import com.edupack.hr.context.models.HumanResourceDepartment;
import com.edupack.hr.context.services.Create.CreateDepartment;
import com.edupack.hr.context.services.HumanResourceDepartmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 14/11/2022
 */
@RestController
@Api(tags = "Human Resource departments")
@RequestMapping("/v1/hr/department")
public class DepartmentController {
    /* Created by knowhow on 14/11/2022 */
    
    private final HumanResourceDepartmentService humanResourceDepartmentService;

    public DepartmentController(HumanResourceDepartmentService humanResourceDepartmentService) {
        this.humanResourceDepartmentService = humanResourceDepartmentService;
    }

    @PostMapping("/create")
    @ApiOperation("Create Department")
    public HumanResourceDepartment createDepartment(@RequestBody CreateDepartment createDepartment) {
        return humanResourceDepartmentService.create(createDepartment);
    }

    @PutMapping("/update-department/{departmentId}")
    @ApiOperation("Update Department")
    public HumanResourceDepartment updateDepartment(@RequestBody CreateDepartment updateDepartmentContext, @PathVariable long departmentId) {
        updateDepartmentContext.setId(departmentId);
        return humanResourceDepartmentService.update(updateDepartmentContext);
    }

    @GetMapping("/all-department")
    @ApiOperation("Get all department")
    public List<HumanResourceDepartment> getAlldepartment (){
        return (List<HumanResourceDepartment>) humanResourceDepartmentService.findAll();
    }


    @GetMapping("/get-by_id-program/{departmentId}")
    @ApiOperation("Get all department")
    public HumanResourceDepartment getDepartment(@PathVariable long departmentId) {
        return humanResourceDepartmentService.findById(departmentId);
    }

    @DeleteMapping("/delete-department/{departmentId}")
    @ApiOperation("Permanently Delete department")
    public HumanResourceDepartment delete(@PathVariable long departmentId) {
        humanResourceDepartmentService.delete(departmentId);
        return null;
    }

    @DeleteMapping("/soft-delete-department/{departmentId}")
    @ApiOperation("Delete department")
    public HumanResourceDepartment softDelete(@PathVariable long departmentId) {
        humanResourceDepartmentService.pseudoDelete(departmentId);
        return null;
    }
}
 