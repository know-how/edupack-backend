package com.edupack.hr.ApiControllers;

import com.edupack.hr.context.models.HumanResourceDepartment;
import com.edupack.hr.context.models.HumanResourceSection;
import com.edupack.hr.context.models.HumanResourceSubDepartment;
import com.edupack.hr.context.services.Create.CreateSection;
import com.edupack.hr.context.services.Create.SubDepartmentCommand;
import com.edupack.hr.context.services.HumanResourceSectionService;
import com.edupack.hr.context.services.HumanResourceSubDepartmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityListeners;
import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 18/2/2023
 */

@RestController
@Api(tags = "Human Resource Department")
@RequestMapping("/v1/hr/department")
@EntityListeners(AuditingEntityListener.class)
public class SectionController {
    /* Created by knowhow on 18/2/2023 */

    private final HumanResourceSubDepartmentService humanResourceSubDepartmentService;
    private final HumanResourceSectionService humanResourceSectionService;

    public SubDepartmentController(
            ) {

    }

    public SectionController(HumanResourceSubDepartmentService humanResourceSubDepartmentService, HumanResourceSectionService humanResourceSectionService) {
        this.humanResourceSubDepartmentService = humanResourceSubDepartmentService;
        this.humanResourceSectionService = humanResourceSectionService;
    }

    @PostMapping("/section/create")
    @ApiOperation("Create Sub Department")
    public HumanResourceSection createSection(@RequestBody CreateSection createSection) {
        return humanResourceSectionService.create(createSection);
    }

    @PostMapping("/update-section/{subSectionId}")
    @ApiOperation("Update Section")
    public HumanResourceSection updateSection(@RequestBody CreateSection updateSectionContext, @PathVariable long subSectionId) {
        updateDepartContext.setId(subDepartmentId);
        return humanResourceSubDepartmentService.update(updateDepartContext);
    }

    @GetMapping("/all-sections")
    @ApiOperation("Get all Section")
    public Collection<HumanResourceSection> getAllSections (){
        return humanResourceSectionService.findAll();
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
}
 