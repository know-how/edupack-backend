package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentJobCategory;
import com.edupack.Recruitment.context.services.RecruitmentJobCategoryService;
import com.edupack.Recruitment.context.services.commands.CreateJobCategory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 14/11/2022
 */
@RestController
@Api("Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentJobCategoryController {
    /* Created by knowhow on 14/11/2022 */

    private final RecruitmentJobCategoryService recruitmentJobCategoryService;

    public RecruitmentJobCategoryController(RecruitmentJobCategoryService recruitmentJobCategoryService) {
        this.recruitmentJobCategoryService = recruitmentJobCategoryService;
    }

    /*Job Categories*/
    @PostMapping("/create-job-category")
    @ApiOperation("Create Job Category")
    public RecruitmentJobCategory createJobCategory(@RequestBody CreateJobCategory createJobCategory) {
        return recruitmentJobCategoryService.create(createJobCategory);
    }

    @PutMapping("/update-job-category/{categoryId}")
    @ApiOperation("Update job category")
    public RecruitmentJobCategory updateJobCategory(@RequestBody CreateJobCategory updateJobContext, @PathVariable long categoryId) {
        updateJobContext.setId(categoryId);
        return recruitmentJobCategoryService.update(updateJobContext);
    }

    @GetMapping("/all-job-categories")
    @ApiOperation("Get all job categories")
    public Collection<RecruitmentJobCategory> getAllCategories (){
        return recruitmentJobCategoryService.findAll();
    }

    @DeleteMapping("/delete-category/{departmentId}")
    @ApiOperation("Permanently Delete category")
    public RecruitmentJobCategory delete(@PathVariable long categoryId) {
        recruitmentJobCategoryService.delete(categoryId);
        return null;
    }

    @DeleteMapping("/soft-delete-category/{departmentId}")
    @ApiOperation("Delete category")
    public RecruitmentJobCategory softDelete(@PathVariable long categoryId) {
        recruitmentJobCategoryService.pseudoDelete(categoryId);
        return null;
    }
    /*End job categories*/
}
 