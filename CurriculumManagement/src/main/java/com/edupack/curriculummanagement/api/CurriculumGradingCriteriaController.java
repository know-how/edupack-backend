package com.edupack.curriculummanagement.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.curriculummanagement.Models.CurriculumGradingCriteria;
import com.edupack.curriculummanagement.services.CurriculumGradingCriteriaService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumGradingCriteria;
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
public class CurriculumGradingCriteriaController {
    private final CurriculumGradingCriteriaService curriculumGradingCriteriaService;

    public CurriculumGradingCriteriaController(CurriculumGradingCriteriaService curriculumGradingCriteriaService) {
        this.curriculumGradingCriteriaService = curriculumGradingCriteriaService;
    }

    @PostMapping("/curriculum-create-grading-criteria")
    @Operation(summary="Create  grading-criteria")
    public CurriculumGradingCriteria create(@RequestBody CreateCurriculumGradingCriteria createCurriculumGradingCriteria) {
        return curriculumGradingCriteriaService.create(createCurriculumGradingCriteria);
    }

    @GetMapping("/all-curriculum-grading-criteria")
    @Operation(summary="Get all  grading-criterias")
    public Collection<CurriculumGradingCriteria> getAllCurriculumGradingCriterias() {
        return curriculumGradingCriteriaService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-curriculum-grading-criteria-pageable")
    @Operation(summary = "Get All Grading criteria Pageable")
    public Page<CurriculumGradingCriteria> getAllPageableTypes(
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
        return  curriculumGradingCriteriaService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @PutMapping("/curriculum-update-grading-criteria/{gradingCriteriaId}")
    @Operation(summary="Update  grading-criteria")
    public CurriculumGradingCriteria update(@RequestBody CreateCurriculumGradingCriteria createCurriculumGradingCriteria, @PathVariable long gradingCriteriaId) {
        createCurriculumGradingCriteria.setId(gradingCriteriaId);
        return curriculumGradingCriteriaService.update(createCurriculumGradingCriteria);
    }

    @Operation(summary = "Activate/Deactivate Section")
    @GetMapping("/activate-grading-criteria/{gradingCriteriaId}/{status}")
    public CurriculumGradingCriteria activateCurriculumGradingCriteria(
            @PathVariable("gradingCriteriaId") Long gradingCriteriaId,
            @PathVariable("status") boolean status) {
        return curriculumGradingCriteriaService.activateOrDeactivate(gradingCriteriaId, status);
    }

    @GetMapping("/get-grading-criteria-by-id/{gradingCriteriaId}")
    @Operation(summary = "Get grading-criteria by id")
    public CurriculumGradingCriteria getCurriculumGradingCriteriaById(@PathVariable long gradingCriteriaId) {
        return curriculumGradingCriteriaService.findById(gradingCriteriaId);
    }

    @DeleteMapping("/delete-grading-criteria/{gradingCriteriaId}")
    @Operation(summary = "Permanently Delete grading-criteria")
    public void delete(@PathVariable long gradingCriteriaId) {
        curriculumGradingCriteriaService.delete(gradingCriteriaId);
    }

    @DeleteMapping("/soft-delete-grading-criteria/{gradingCriteriaId}")
    @Operation(summary = "Delete grading-criteria")
    public void softDelete(@PathVariable long gradingCriteriaId) {
        curriculumGradingCriteriaService.pseudoDelete(gradingCriteriaId);
    }
}
