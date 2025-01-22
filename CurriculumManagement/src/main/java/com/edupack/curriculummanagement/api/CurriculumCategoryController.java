package com.edupack.curriculummanagement.api;

import com.edupack.curriculummanagement.Models.CurriculumCategory;
import com.edupack.curriculummanagement.services.CurriculumCategoryService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCategory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.api
 * @DATE : 01/18/2025
 */
@RestController
@Tag(name = "Curriculum")
@RequestMapping("/v1/curriculum")
public class CurriculumCategoryController {
    private final CurriculumCategoryService curriculumCategoryService;

    public CurriculumCategoryController(CurriculumCategoryService curriculumCategoryService) {
        this.curriculumCategoryService = curriculumCategoryService;
    }

    @PostMapping("/curriculum-create-category")
    @Operation(summary="Create  category")
    public CurriculumCategory create(@RequestBody CreateCurriculumCategory createCurriculumCategory) {
        return curriculumCategoryService.create(createCurriculumCategory);
    }

    @GetMapping("/all-curriculum-category")
    @Operation(summary="Get all  categorys")
    public Collection<CurriculumCategory> getAllCurriculumCategorys() {
        return curriculumCategoryService.findAllAndDeletedIsFalse();
    }

    @PutMapping("/curriculum-update-category/{categoryId}")
    @Operation(summary="Update  category")
    public CurriculumCategory update(@RequestBody CreateCurriculumCategory createCurriculumCategory, @PathVariable long categoryId) {
        createCurriculumCategory.setId(categoryId);
        return curriculumCategoryService.update(createCurriculumCategory);
    }

    @Operation(summary = "Activate/Deactivate Category")
    @GetMapping("/activate-category/{categoryId}/{status}")
    public CurriculumCategory activateCurriculumCategory(
            @PathVariable("categoryId") Long categoryId,
            @PathVariable("status") boolean status) {
        return curriculumCategoryService.activateOrDeactivate(categoryId, status);
    }

    @GetMapping("/get-category-by-id/{categoryId}")
    @Operation(summary = "Get category by id")
    public CurriculumCategory getCurriculumCategoryById(@PathVariable long categoryId) {
        return curriculumCategoryService.findById(categoryId);
    }

    @DeleteMapping("/delete-category/{categoryId}")
    @Operation(summary = "Permanently Delete category")
    public CurriculumCategory delete(@PathVariable long categoryId) {
        curriculumCategoryService.delete(categoryId);
        return null;
    }

    @DeleteMapping("/soft-delete-category/{categoryId}")
    @Operation(summary = "Delete category")
    public CurriculumCategory softDelete(@PathVariable long categoryId) {
        curriculumCategoryService.pseudoDelete(categoryId);
        return null;
    }
}
