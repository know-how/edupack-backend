package com.edupack.curriculummanagement.api;

import com.edupack.curriculummanagement.Models.CurriculumCourseResource;
import com.edupack.curriculummanagement.services.CurriculumCourseResourceService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourseResource;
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
public class CurriculumCourseResourceController {
    private final CurriculumCourseResourceService curriculumCourseResourceService;

    public CurriculumCourseResourceController(CurriculumCourseResourceService curriculumCourseResourceService) {
        this.curriculumCourseResourceService = curriculumCourseResourceService;
    }

    @PostMapping("/curriculum-create-course-resource")
    @Operation(summary="Create  course-resource")
    public CurriculumCourseResource create(@RequestBody CreateCurriculumCourseResource createCurriculumCourseResource) {
        return curriculumCourseResourceService.create(createCurriculumCourseResource);
    }

    @GetMapping("/all-curriculum-course-resource")
    @Operation(summary="Get all  course-resources")
    public Collection<CurriculumCourseResource> getAllCurriculumCourseResources() {
        return curriculumCourseResourceService.findAllAndDeletedIsFalse();
    }

    @PutMapping("/curriculum-update-course-resource/{courseResourceId}")
    @Operation(summary="Update  course-resource")
    public CurriculumCourseResource update(@RequestBody CreateCurriculumCourseResource createCurriculumCourseResource, @PathVariable long courseResourceId) {
        createCurriculumCourseResource.setId(courseResourceId);
        return curriculumCourseResourceService.update(createCurriculumCourseResource);
    }

    @Operation(summary = "Activate/Deactivate CourseResource")
    @GetMapping("/activate-course-resource/{courseResourceId}/{status}")
    public CurriculumCourseResource activateCurriculumCourseResource(
            @PathVariable("courseResourceId") Long courseResourceId,
            @PathVariable("status") boolean status) {
        return curriculumCourseResourceService.activateOrDeactivate(courseResourceId, status);
    }

    @GetMapping("/get-course-resource-by-id/{courseResourceId}")
    @Operation(summary = "Get course-resource by id")
    public CurriculumCourseResource getCurriculumCourseResourceById(@PathVariable long courseResourceId) {
        return curriculumCourseResourceService.findById(courseResourceId);
    }

    @DeleteMapping("/delete-course-resource/{courseResourceId}")
    @Operation(summary = "Permanently Delete course-resource")
    public CurriculumCourseResource delete(@PathVariable long courseResourceId) {
        curriculumCourseResourceService.delete(courseResourceId);
        return null;
    }

    @DeleteMapping("/soft-delete-course-resource/{courseResourceId}")
    @Operation(summary = "Delete course-resource")
    public CurriculumCourseResource softDelete(@PathVariable long courseResourceId) {
        curriculumCourseResourceService.pseudoDelete(courseResourceId);
        return null;
    }
}
