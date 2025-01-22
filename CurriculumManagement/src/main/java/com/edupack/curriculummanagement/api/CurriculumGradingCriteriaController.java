package com.edupack.curriculummanagement.api;

import com.edupack.curriculummanagement.Models.CurriculumGradingCriteria;
import com.edupack.curriculummanagement.services.CurriculumGradingCriteriaService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumGradingCriteria;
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
    public CurriculumGradingCriteria delete(@PathVariable long gradingCriteriaId) {
        curriculumGradingCriteriaService.delete(gradingCriteriaId);
        return null;
    }

    @DeleteMapping("/soft-delete-grading-criteria/{gradingCriteriaId}")
    @Operation(summary = "Delete grading-criteria")
    public CurriculumGradingCriteria softDelete(@PathVariable long gradingCriteriaId) {
        curriculumGradingCriteriaService.pseudoDelete(gradingCriteriaId);
        return null;
    }
}
