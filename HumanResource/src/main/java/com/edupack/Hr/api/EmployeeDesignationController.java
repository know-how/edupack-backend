package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceDesignation;
import com.edupack.Hr.context.Models.HumanResourceEmployeeGrade;
import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.Hr.context.services.commands.CreateDesignation;
import com.edupack.Hr.context.services.HumanResourceDesignationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityListeners;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 14/11/2022
 */
@RestController
@Tag(name = "Human Resource HR")
@RequestMapping("/v1/hr")
@EntityListeners(AuditingEntityListener.class)
public class EmployeeDesignationController {
    /* Created by knowhow on 14/11/2022 */

    private final HumanResourceDesignationService humanResourceDesignationService;

    public EmployeeDesignationController(HumanResourceDesignationService humanResourceDesignationService) {
        this.humanResourceDesignationService = humanResourceDesignationService;
    }

    @PostMapping("/create-designation")
    @Operation(summary="Create designation")
    public HumanResourceDesignation createDesignation(@RequestBody CreateDesignation createDesignation) {
        return humanResourceDesignationService.create(createDesignation);
    }

    @PostMapping("/update-designation/{designationId}")
    @ApiOperation("Update Designation")
    public HumanResourceDesignation updateGrade(@RequestBody CreateDesignation updateDesignationContext, @PathVariable long designationId) {
        updateDesignationContext.setId(designationId);
        return humanResourceDesignationService.update(updateDesignationContext);
    }

    @GetMapping("/all-designation")
    @ApiOperation("Get all designations")
    public List<HumanResourceDesignation> getAllDesignation (){
        return (List<HumanResourceDesignation>) humanResourceDesignationService.findAll();
    }

    @Operation(summary = "Activate/Deactivate Designation")
    @GetMapping("/activate-designation/{designationId}/{status}")
    public HumanResourceDesignation activateDesignation(
            @PathVariable("designationId") long designationId,
            @PathVariable("status") boolean status) {
        return humanResourceDesignationService.activateOrDeactivate(designationId, status);
    }

    @GetMapping("/get-by-id-designation/{designationId}")
    @ApiOperation("Get designation by id")
    public HumanResourceDesignation getDesignation(@PathVariable long designationId) {
        return humanResourceDesignationService.findById(designationId);
    }

    @DeleteMapping("/soft-delete-designation/{designationId}")
    @ApiOperation("Delete designation")
    public HumanResourceEmployeeGrade pseudoDeleteDesignation(@PathVariable long designationId) {
        humanResourceDesignationService.pseudoDelete(designationId);
        return null;
    }

    @PostMapping("/delete-designation/{designationId}")
    @ApiOperation("Delete designation")
    public HumanResourceEmployeeGrade deleteDesignation(@PathVariable long designationId) {
        humanResourceDesignationService.delete(designationId);
        return null;
    }
}
 