package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Hr.context.Models.HumanResourceEmployeeGrade;
import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.Hr.context.services.commands.SubDepartmentCommand;
import com.edupack.Hr.context.services.HumanResourceDepartmentService;
import com.edupack.Hr.context.services.HumanResourceSubDepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.EntityListeners;
import java.util.Collection;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.com.edupack.settings.Controllers
 * @Date 8/11/2022
 */

@RestController
@RequestMapping("/v1/hr")
@Tag(name = "Human Resource HR")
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

    @PostMapping("/create-sub-department")
    @Operation(summary="Create Sub Department")
    public HumanResourceSubDepartment createSubDepartment(@RequestBody SubDepartmentCommand createSubDepartmentCommand) {
        return humanResourceSubDepartmentService.create(createSubDepartmentCommand);
    }

    @PostMapping("/update-sub-department/{subDepartmentId}")
    @Operation(summary="Update Department")
    public HumanResourceSubDepartment updateDepartment(@RequestBody SubDepartmentCommand updateDepartContext, @PathVariable long subDepartmentId) {
        updateDepartContext.setId(subDepartmentId);
        return humanResourceSubDepartmentService.update(updateDepartContext);
    }

    @GetMapping("/all-sub-department")
    @Operation(summary = "Get all Sub Department")
    public Collection<HumanResourceSubDepartment> getAllSubDepartment (){
        return humanResourceSubDepartmentService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/get-by_id-sub-department/{subDepartmentId}")
    @Operation(summary="Get Sub Department by id")
    public HumanResourceSubDepartment getDepartment(@PathVariable long subDepartmentId) {
        return humanResourceSubDepartmentService.findById(subDepartmentId);
    }

    @Operation(summary = "Activate/Deactivate Sub department")
    @GetMapping("/activate-sub-department/{subDeparmentId}/{status}")
    public HumanResourceSubDepartment activateSubDepartment(
            @PathVariable("subDeparmentId") long subDeparmentId,
            @PathVariable("status") boolean status) {
        return humanResourceSubDepartmentService.activateOrDeactivate(subDeparmentId, status);
    }

    @GetMapping("/get-all-sub_department-by_departmet-id/{departmentId}")
    @Operation(summary = "Get all Sub Departments in a department")
    public HumanResourceDepartment getSubInDepartment(@PathVariable long departmentId) {
        return humanResourceDepartmentService.findById(departmentId);
    }

    @DeleteMapping("/delete-sub-department/{subDepartmentId}")
    @Operation(summary="Delete Department")
    public HumanResourceSubDepartment delete(@PathVariable long subDepartmentId) {
         humanResourceSubDepartmentService.delete(subDepartmentId);
         return null;
    }

    @DeleteMapping("/soft-delete-sub-department/{subDepartmentId}")
    @Operation(summary="Soft Delete Department")
    public HumanResourceSubDepartment softDelete(@PathVariable long subDepartmentId) {
         humanResourceSubDepartmentService.pseudoDelete(subDepartmentId);
         return null;
    }
}
 