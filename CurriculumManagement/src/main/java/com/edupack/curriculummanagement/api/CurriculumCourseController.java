package com.edupack.curriculummanagement.api;

import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.curriculummanagement.services.CurriculumCourseService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourse;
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
public class CurriculumCourseController {
    private final CurriculumCourseService curriculumCourseService;

    public CurriculumCourseController(CurriculumCourseService curriculumCourseService) {
        this.curriculumCourseService = curriculumCourseService;
    }

    @PostMapping("/curriculum-create-course")
    @Operation(summary="Create  course")
    public CurriculumCourse create(@RequestBody CreateCurriculumCourse createCurriculumCourse) {
        return curriculumCourseService.create(createCurriculumCourse);
    }

    @GetMapping("/all-curriculum-course")
    @Operation(summary="Get all  courses")
    public Collection<CurriculumCourse> getAllCurriculumCourses() {
        return curriculumCourseService.findAllAndDeletedIsFalse();
    }

    @PutMapping("/curriculum-update-course/{courseId}")
    @Operation(summary="Update  course")
    public CurriculumCourse update(@RequestBody CreateCurriculumCourse createCurriculumCourse, @PathVariable long courseId) {
        createCurriculumCourse.setId(courseId);
        return curriculumCourseService.update(createCurriculumCourse);
    }

    @Operation(summary = "Activate/Deactivate Course")
    @GetMapping("/activate-course/{courseId}/{status}")
    public CurriculumCourse activateCurriculumCourse(
            @PathVariable("courseId") Long courseId,
            @PathVariable("status") boolean status) {
        return curriculumCourseService.activateOrDeactivate(courseId, status);
    }

    @GetMapping("/get-course-by-id/{courseId}")
    @Operation(summary = "Get course by id")
    public CurriculumCourse getCurriculumCourseById(@PathVariable long courseId) {
        return curriculumCourseService.findById(courseId);
    }

    @DeleteMapping("/delete-course/{courseId}")
    @Operation(summary = "Permanently Delete course")
    public CurriculumCourse delete(@PathVariable long courseId) {
        curriculumCourseService.delete(courseId);
        return null;
    }

    @DeleteMapping("/soft-delete-course/{courseId}")
    @Operation(summary = "Delete course")
    public CurriculumCourse softDelete(@PathVariable long courseId) {
        curriculumCourseService.pseudoDelete(courseId);
        return null;
    }
}
