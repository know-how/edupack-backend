package com.edupack.curriculummanagement.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.curriculummanagement.Models.CurriculumCategory;
import com.edupack.curriculummanagement.services.CurriculumCategoryService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCategory;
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
    @Operation(summary="Get all curriculum  categories")
    public Collection<CurriculumCategory> getAllCurriculumCategorys() {
        return curriculumCategoryService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-curriculum-category-pageable")
    @Operation(summary = "Get All curriculum  categories Pageable")
    public Page<CurriculumCategory> getAllPageableTypes(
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
        return  curriculumCategoryService.findAllAndDeletedIsFalse(pageable, searchQuery);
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
    public void delete(@PathVariable long categoryId) {
        curriculumCategoryService.delete(categoryId);
    }

    @DeleteMapping("/soft-delete-category/{categoryId}")
    @Operation(summary = "Delete category")
    public void softDelete(@PathVariable long categoryId) {
        curriculumCategoryService.pseudoDelete(categoryId);
    }
}
