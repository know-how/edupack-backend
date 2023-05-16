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
import java.util.List;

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
    public HumanResourceSection updateSection(@RequestBody CreateSection updateSectionContext, @PathVariable long sectionId) {
        updateSectionContext.setId(sectionId);
        return humanResourceSectionService.update(updateSectionContext);
    }

    @GetMapping("/all-sections")
    @ApiOperation("Get all Section")
    public List<HumanResourceSection> getAllSections (){

        return (List<HumanResourceSection>) humanResourceSectionService.findAll();
    }

    @GetMapping("/get-by_id-sesction/{sectionId}")
    @ApiOperation("Get Section by id")
    public HumanResourceSubDepartment getDepartment(@PathVariable long subDepartmentId) {
        return humanResourceSubDepartmentService.findById(subDepartmentId);
    }

    @GetMapping("/get-all-section-by_departmet-id/{subDepartmentId}")
    @ApiOperation("Get all Sections in a sub department")
    public HumanResourceSection getSubInDepartment(@PathVariable long subDepartmentId) {
        return humanResourceSectionService.findById(subDepartmentId);
    }

    @DeleteMapping("/soft-delete-section/{sectionId}")
    @ApiOperation("Delete Department")
    public HumanResourceSection softDelete(@PathVariable long sectionId) {
        humanResourceSectionService.pseudoDelete(sectionId);
        return null;
    }

    @DeleteMapping("/delete-section/{sectionId}")
    @ApiOperation("Delete Department")
    public HumanResourceSection delete(@PathVariable long sectionId) {
        humanResourceSectionService.delete(sectionId);
        return null;
    }
}
 