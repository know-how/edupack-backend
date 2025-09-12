package com.edupack.curriculummanagement.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.curriculummanagement.Models.CurriculumCourseSection;
import com.edupack.curriculummanagement.services.CurriculumCoursesSectionService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourseSection;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    @GetMapping("/all-curriculum-section-pageable")
    @Operation(summary = "Get AllCurriculum Pageable")
    public Page<CurriculumCourseSection> getAllPageableTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return  curriculumSectionService.findAllAndDeletedIsFalse(pageable, searchQuery);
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
    public void delete(@PathVariable long sectionId) {
        curriculumSectionService.delete(sectionId);
    }

    @DeleteMapping("/soft-delete-section/{sectionId}")
    @Operation(summary = "Delete section")
    public void softDelete(@PathVariable long sectionId) {
        curriculumSectionService.pseudoDelete(sectionId);
    }
}
