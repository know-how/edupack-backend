package com.edupack.hr.ApiControllers;

import com.edupack.hr.context.models.HumanResourceDesignation;
import com.edupack.hr.context.models.HumanResourceEmployeeGrade;
import com.edupack.hr.context.services.Create.CreateDesignation;
import com.edupack.hr.context.services.HumanResourceDesignationService;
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
@Api(value = "Human Resource Employee designation")
@RequestMapping("/v1/hr/employee")
public class EmployeeDesignationController {
    /* Created by knowhow on 14/11/2022 */

    private final HumanResourceDesignationService humanResourceDesignationService;

    public EmployeeDesignationController(HumanResourceDesignationService humanResourceDesignationService) {
        this.humanResourceDesignationService = humanResourceDesignationService;
    }

    @PostMapping("/designation/create")
    @ApiOperation("Create designation")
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

    @GetMapping("/get-by_id-designation/{designationId}")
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
 