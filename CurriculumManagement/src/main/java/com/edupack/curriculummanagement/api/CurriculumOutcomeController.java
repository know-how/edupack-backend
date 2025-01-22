package com.edupack.curriculummanagement.api;

import com.edupack.curriculummanagement.Models.CurriculumOutcome;
import com.edupack.curriculummanagement.services.CurriculumOutcomeService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumOutcome;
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
public class CurriculumOutcomeController {
    private final CurriculumOutcomeService curriculumOutcomeService;

    public CurriculumOutcomeController(CurriculumOutcomeService curriculumOutcomeService) {
        this.curriculumOutcomeService = curriculumOutcomeService;
    }

    @PostMapping("/curriculum-create-outcome")
    @Operation(summary="Create  outcome")
    public CurriculumOutcome create(@RequestBody CreateCurriculumOutcome createCurriculumOutcome) {
        return curriculumOutcomeService.create(createCurriculumOutcome);
    }

    @GetMapping("/all-curriculum-outcome")
    @Operation(summary="Get all  outcomes")
    public Collection<CurriculumOutcome> getAllCurriculumOutcomes() {
        return curriculumOutcomeService.findAllAndDeletedIsFalse();
    }

    @PutMapping("/curriculum-update-outcome/{outcomeId}")
    @Operation(summary="Update  outcome")
    public CurriculumOutcome update(@RequestBody CreateCurriculumOutcome createCurriculumOutcome, @PathVariable long outcomeId) {
        createCurriculumOutcome.setId(outcomeId);
        return curriculumOutcomeService.update(createCurriculumOutcome);
    }

    @Operation(summary = "Activate/Deactivate Outcome")
    @GetMapping("/activate-outcome/{outcomeId}/{status}")
    public CurriculumOutcome activateCurriculumOutcome(
            @PathVariable("outcomeId") Long outcomeId,
            @PathVariable("status") boolean status) {
        return curriculumOutcomeService.activateOrDeactivate(outcomeId, status);
    }

    @GetMapping("/get-outcome-by-id/{outcomeId}")
    @Operation(summary = "Get outcome by id")
    public CurriculumOutcome getCurriculumOutcomeById(@PathVariable long outcomeId) {
        return curriculumOutcomeService.findById(outcomeId);
    }

    @DeleteMapping("/delete-outcome/{outcomeId}")
    @Operation(summary = "Permanently Delete outcome")
    public CurriculumOutcome delete(@PathVariable long outcomeId) {
        curriculumOutcomeService.delete(outcomeId);
        return null;
    }

    @DeleteMapping("/soft-delete-outcome/{outcomeId}")
    @Operation(summary = "Delete outcome")
    public CurriculumOutcome softDelete(@PathVariable long outcomeId) {
        curriculumOutcomeService.pseudoDelete(outcomeId);
        return null;
    }
}
