package com.edupack.Recruitment.api;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Recruitment.context.Models.RecruitmentJobCategory;
import com.edupack.Recruitment.context.services.RecruitmentJobCategoryService;
import com.edupack.Recruitment.context.services.commands.CreateJobCategory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 14/11/2022
 */
@RestController
@Tag(name = "Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentJobCategoryController {
    /* Created by knowhow on 14/11/2022 */

    private final RecruitmentJobCategoryService recruitmentJobCategoryService;

    public RecruitmentJobCategoryController(RecruitmentJobCategoryService recruitmentJobCategoryService) {
        this.recruitmentJobCategoryService = recruitmentJobCategoryService;
    }

    /*Job Categories*/
    @PostMapping("/create-job-category")
    @Operation(summary = "Create Job Category")
    public RecruitmentJobCategory createJobCategory(@RequestBody CreateJobCategory createJobCategory) {
        return recruitmentJobCategoryService.create(createJobCategory);
    }

    @PutMapping("/update-job-category/{categoryId}")
    @Operation(summary="Update job category")
    public RecruitmentJobCategory updateJobCategory(@RequestBody CreateJobCategory updateJobContext, @PathVariable long categoryId) {
        updateJobContext.setId(categoryId);
        return recruitmentJobCategoryService.update(updateJobContext);
    }

    @GetMapping("/all-job-categories")
    @Operation(summary="Get all job categories")
    public Collection<RecruitmentJobCategory> getAllCategories (){
        return recruitmentJobCategoryService.findAllAndDeletedIsFalse();
    }

    @Operation(summary = "Activate/Deactivate Job Category")
    @GetMapping("/activate-job-category/{jobCategoryId}/{status}")
    public RecruitmentJobCategory activateJobCategory(
            @PathVariable("jobCategoryId") Long jobCategoryId,
            @PathVariable("status") boolean status) {
        return recruitmentJobCategoryService.activateOrDeactivate(jobCategoryId, status);
    }

    @GetMapping("/get-job-category-by-id/{jobCategoryId}")
    @Operation(summary = "Get Job category by id")
    public RecruitmentJobCategory getDepartment(@PathVariable long jobCategoryId) {
        return recruitmentJobCategoryService.findById(jobCategoryId);
    }

    @DeleteMapping("/delete-job-category/{jobCategoryId}")
    @Operation(summary = "Permanently Delete category")
    public RecruitmentJobCategory delete(@PathVariable long jobCategoryId) {
        recruitmentJobCategoryService.delete(jobCategoryId);
        return null;
    }

    @DeleteMapping("/soft-delete-job-category/{jobCategoryId}")
    @Operation(summary = "Delete category")
    public RecruitmentJobCategory softDelete(@PathVariable long jobCategoryId) {
        recruitmentJobCategoryService.pseudoDelete(jobCategoryId);
        return null;
    }
    /*End job categories*/
}
 