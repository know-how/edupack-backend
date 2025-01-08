package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceSection;
import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.Hr.context.services.commands.CreateSection;
import com.edupack.Hr.context.services.HumanResourceSectionService;
import com.edupack.Hr.context.services.HumanResourceSubDepartmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.EntityListeners;

import java.util.Collection;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 18/2/2023
 */

@RestController
@RequestMapping("/v1/hr")
@Tag(name = "Human Resource HR")
@EntityListeners(AuditingEntityListener.class)
public class SectionController {
    /* Created by knowhow on 18/2/2023 */
    private final HumanResourceSectionService humanResourceSectionService;


    public SectionController(HumanResourceSectionService humanResourceSectionService) {
        this.humanResourceSectionService = humanResourceSectionService;
    }

    @PostMapping("/create-section")
    @ApiOperation("Create Section")
    public HumanResourceSection createSection(@RequestBody CreateSection createSection) {
        return humanResourceSectionService.create(createSection);
    }

    @PostMapping("/update-section/{sectionId}")
    @Operation(summary = "Update Section")
    public HumanResourceSection updateSection(@RequestBody CreateSection updateSectionContext, @PathVariable long sectionId) {
        updateSectionContext.setId(sectionId);
        return humanResourceSectionService.update(updateSectionContext);
    }

    @GetMapping("/all-sections")
    @Operation(summary="Get all Section")
    public Collection<HumanResourceSection> getAllSections (){
        return humanResourceSectionService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/get-by-id-sesction/{sectionId}")
    @ApiOperation("Get Section by id")
    public HumanResourceSection getSection(@PathVariable long sectionId) {
        return humanResourceSectionService.findById(sectionId);
    }

    @Operation(summary = "Activate/Deactivate Section")
    @GetMapping("/activate-section/{sectionId}/{status}")
    public HumanResourceSection activateSubDepartment(
            @PathVariable("sectionId") long sectionId,
            @PathVariable("status") boolean status) {
        return humanResourceSectionService.activateOrDeactivate(sectionId, status);
    }

    @GetMapping("/get-all-section-by-sub-departmet-id/{subDepartmentId}")
    @Operation(summary = "Get all Sections in a sub department")
    public HumanResourceSection getSubInDepartment(@PathVariable long subDepartmentId) {
        return humanResourceSectionService.findById(subDepartmentId);
    }

    @DeleteMapping("/soft-delete-section/{sectionId}")
    @Operation(summary = "Soft Delete section")
    public HumanResourceSection softDelete(@PathVariable long sectionId) {
        humanResourceSectionService.pseudoDelete(sectionId);
        return null;
    }

    @DeleteMapping("/delete-section/{sectionId}")
    @Operation(summary="Delete section")
    public HumanResourceSection delete(@PathVariable long sectionId) {
        humanResourceSectionService.delete(sectionId);
        return null;
    }
}
 