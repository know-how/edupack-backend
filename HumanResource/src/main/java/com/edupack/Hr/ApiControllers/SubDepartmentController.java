package com.edupack.Hr.ApiControllers;

import com.edupack.Hr.context.models.HumanResourceDepartment;
import com.edupack.Hr.context.models.HumanResourceSubDepartment;
import com.edupack.Hr.context.services.commands.SubDepartmentCommand;
import com.edupack.Hr.context.services.HumanResourceDepartmentService;
import com.edupack.Hr.context.services.HumanResourceSubDepartmentService;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityListeners;
import java.util.Collection;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.com.edupack.settings.Controllers
 * @Date 8/11/2022
 */

@RestController
@Api(tags = "Human Resource Sub Departments")
@RequestMapping("/v1/hr/department")
@EntityListeners(AuditingEntityListener.class)
public class SubDepartmentController {
    /* Created by knowhow on 8/11/2022 */

    private final HumanResourceSubDepartmentService humanResourceSubDepartmentService;
    private final HumanResourceDepartmentService humanResourceDepartmentService;

    public SubDepartmentController(
            HumanResourceSubDepartmentService humanResourceSubDepartmentService,
            HumanResourceDepartmentService humanResourceDepartmentService) {
        this.humanResourceSubDepartmentService = humanResourceSubDepartmentService;
        this.humanResourceDepartmentService = humanResourceDepartmentService;
    }

    @PostMapping("/sub-department/create")
    @ApiOperation("Create Sub Department")
    public HumanResourceSubDepartment createSubDepartment(@RequestBody SubDepartmentCommand createSubDepartmentCommand) {
        return humanResourceSubDepartmentService.create(createSubDepartmentCommand);
    }

    @PostMapping("/update-sub-department/{subDepartmentId}")
    @ApiOperation("Update Department")
    public HumanResourceSubDepartment updateDepartment(@RequestBody SubDepartmentCommand updateDepartContext, @PathVariable long subDepartmentId) {
        updateDepartContext.setId(subDepartmentId);
        return humanResourceSubDepartmentService.update(updateDepartContext);
    }

    @GetMapping("/all-sub-department")
    @ApiOperation("Get all Sub Department")
    public Collection<HumanResourceSubDepartment> getAllSubDepartment (){
        return (List<HumanResourceSubDepartment>) humanResourceSubDepartmentService.findAll();
    }

    @GetMapping("/get-by_id-sub_department/{subDepartmentId}")
    @ApiOperation("Get Sub Department by id")
    public HumanResourceSubDepartment getDepartment(@PathVariable long subDepartmentId) {
        return humanResourceSubDepartmentService.findById(subDepartmentId);
    }

    @GetMapping("/get-all-sub_department-by_departmet-id/{departmentId}")
    @ApiOperation("Get all Sub Departments in a department")
    public HumanResourceDepartment getSubInDepartment(@PathVariable long departmentId) {
        return humanResourceDepartmentService.findById(departmentId);
    }

    @DeleteMapping("/delete-sub_department/{subDepartmentId}")
    @ApiOperation("Delete Department")
    public HumanResourceSubDepartment delete(@PathVariable long subDepartmentId) {
         humanResourceSubDepartmentService.delete(subDepartmentId);
         return null;
    }

    @DeleteMapping("/soft-delete-sub_department/{subDepartmentId}")
    @ApiOperation("Soft Delete Department")
    public HumanResourceSubDepartment softDelete(@PathVariable long subDepartmentId) {
         humanResourceSubDepartmentService.pseudoDelete(subDepartmentId);
         return null;
    }
}
 