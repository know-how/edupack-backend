package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentJobCategory;
import com.edupack.Recruitment.context.services.RecruitmentJobCategoryService;
import com.edupack.Recruitment.context.services.commands.CreateJobCategory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.api
 * @Date 14/11/2022
 */
@RestController
@Tag(name = "Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentJobCategoryController {
    private final RecruitmentJobCategoryService recruitmentJobCategoryService;

    public RecruitmentJobCategoryController(RecruitmentJobCategoryService recruitmentJobCategoryService) {
        this.recruitmentJobCategoryService = recruitmentJobCategoryService;
    }

    /* Job Categories */
    @PostMapping("/create-job-category")
    @Operation(summary = "Create Job Category")
    public RecruitmentJobCategory createJobCategory(@RequestBody CreateJobCategory createJobCategory) {
        return recruitmentJobCategoryService.create(createJobCategory);
    }

    @PutMapping("/update-job-category/{categoryId}")
    @Operation(summary = "Update Job Category")
    public RecruitmentJobCategory updateJobCategory(@RequestBody CreateJobCategory updateJobContext, @PathVariable long categoryId) {
        updateJobContext.setId(categoryId);
        return recruitmentJobCategoryService.update(updateJobContext);
    }

    @GetMapping("/all-job-categories")
    @Operation(summary = "Get All Job Categories")
    public Collection<RecruitmentJobCategory> getAllCategories() {
        return recruitmentJobCategoryService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-job-categories-pageable")
    @Operation(summary = "Get All Job Categories Pageable")
    public Page<RecruitmentJobCategory> getAllCategoriesPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {

        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }
        Pageable pageable = PageRequest.of(page, size, sorting);
        return  recruitmentJobCategoryService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/activate-job-category/{jobCategoryId}/{status}")
    @Operation(summary = "Activate/Deactivate Job Category")
    public RecruitmentJobCategory activateJobCategory(
            @PathVariable("jobCategoryId") Long jobCategoryId,
            @PathVariable("status") boolean status) {
        return recruitmentJobCategoryService.activateOrDeactivate(jobCategoryId, status);
    }

    @GetMapping("/get-job-category-by-id/{jobCategoryId}")
    @Operation(summary = "Get Job Category by ID")
    public RecruitmentJobCategory getJobCategoryById(@PathVariable long jobCategoryId) {
        return recruitmentJobCategoryService.findById(jobCategoryId);
    }

    @DeleteMapping("/delete-job-category/{jobCategoryId}")
    @Operation(summary = "Permanently Delete Job Category")
    public void delete(@PathVariable long jobCategoryId) {
        recruitmentJobCategoryService.delete(jobCategoryId);
    }

    @DeleteMapping("/soft-delete-job-category/{jobCategoryId}")
    @Operation(summary = "Soft Delete Job Category")
    public void softDelete(@PathVariable long jobCategoryId) {
        recruitmentJobCategoryService.pseudoDelete(jobCategoryId);
    }
    /* End Job Categories */
}