package com.edupack.curriculummanagement.api;

import com.edupack.curriculummanagement.Models.CurriculumCourseSection;
import com.edupack.curriculummanagement.services.CurriculumCoursesSectionService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourseSection;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.api
 * @DATE : 01/19/2025
 */
@RestController
@Tag(name = "Curriculum")
@RequestMapping("/v1/curriculum")
public class CurriculumCourseSectionController {
    private final CurriculumCoursesSectionService curriculumSectionService;

    public CurriculumCourseSectionController(CurriculumCoursesSectionService curriculumSectionService) {
        this.curriculumSectionService = curriculumSectionService;
    }

    @PostMapping("/curriculum-create-section")
    @Operation(summary="Create  section")
    public CurriculumCourseSection create(@RequestBody CreateCurriculumCourseSection createCurriculumCourseSection) {
        return curriculumSectionService.create(createCurriculumCourseSection);
    }

    @GetMapping("/all-curriculum-section")
    @Operation(summary="Get all  sections")
    public Collection<CurriculumCourseSection> getAllCurriculumCourseSections() {
        return curriculumSectionService.findAllAndDeletedIsFalse();
    }

    @PutMapping("/curriculum-update-section/{sectionId}")
    @Operation(summary="Update  section")
    public CurriculumCourseSection updateCurriculumSection(@RequestBody CreateCurriculumCourseSection createCurriculumCourseSection, @PathVariable long sectionId) {
        createCurriculumCourseSection.setId(sectionId);
        return curriculumSectionService.update(createCurriculumCourseSection);
    }

    @Operation(summary = "Activate/Deactivate Section")
    @GetMapping("/activate-section/{sectionId}/{status}")
    public CurriculumCourseSection activateCurriculumCourseSection(
            @PathVariable("sectionId") Long sectionId,
            @PathVariable("status") boolean status) {
        return curriculumSectionService.activateOrDeactivate(sectionId, status);
    }

    @GetMapping("/get-section-by-id/{sectionId}")
    @Operation(summary = "Get section by id")
    public CurriculumCourseSection getCurriculumCourseSectionById(@PathVariable long sectionId) {
        return curriculumSectionService.findById(sectionId);
    }

    @DeleteMapping("/delete-section/{sectionId}")
    @Operation(summary = "Permanently Delete section")
    public CurriculumCourseSection delete(@PathVariable long sectionId) {
        curriculumSectionService.delete(sectionId);
        return null;
    }

    @DeleteMapping("/soft-delete-section/{sectionId}")
    @Operation(summary = "Delete section")
    public CurriculumCourseSection softDelete(@PathVariable long sectionId) {
        curriculumSectionService.pseudoDelete(sectionId);
        return null;
    }
}
