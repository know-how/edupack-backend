package com.edupack.curriculummanagement.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.curriculummanagement.Models.CurriculumOutcome;
import com.edupack.curriculummanagement.services.CurriculumOutcomeService;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumOutcome;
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

    @GetMapping("/all-curriculum-outcome-pageable")
    @Operation(summary = "Get Curriculum outcomes Pageable")
    public Page<CurriculumOutcome> getAllPageableTypes(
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
        return  curriculumOutcomeService.findAllAndDeletedIsFalse(pageable, searchQuery);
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
    public void delete(@PathVariable long outcomeId) {
        curriculumOutcomeService.delete(outcomeId);
    }

    @DeleteMapping("/soft-delete-outcome/{outcomeId}")
    @Operation(summary = "Delete outcome")
    public void softDelete(@PathVariable long outcomeId) {
        curriculumOutcomeService.pseudoDelete(outcomeId);
    }
}
