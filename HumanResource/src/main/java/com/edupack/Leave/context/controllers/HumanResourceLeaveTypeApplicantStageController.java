package com.edupack.Leave.context.controllers;

import com.edupack.Leave.context.Models.HumanResourceLeaveTypeApplicantStage;
import com.edupack.Leave.context.services.HumanResourceLeaveTypeApplicantStageService;
import com.edupack.Leave.context.services.commands.CreateLeaveTypeApplicantStage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.controllers
 * @Date 20/09/2023
 */
@RestController
@Tag(name = "Human Resource Leave")
@RequestMapping("/v1/hr/leave")
public class HumanResourceLeaveTypeApplicantStageController {

    private final HumanResourceLeaveTypeApplicantStageService humanResourceLeaveTypeApplicantStageService;

    public HumanResourceLeaveTypeApplicantStageController(HumanResourceLeaveTypeApplicantStageService humanResourceLeaveTypeApplicantStageService) {
        this.humanResourceLeaveTypeApplicantStageService = humanResourceLeaveTypeApplicantStageService;
    }

    @PostMapping("/type-applicant-stage")
    @Operation(summary = "Create leave type applicant stage")
    public HumanResourceLeaveTypeApplicantStage create(@RequestBody CreateLeaveTypeApplicantStage createLeaveTypeApplicantStage) {
        return humanResourceLeaveTypeApplicantStageService.create(createLeaveTypeApplicantStage);
    }

    @PutMapping("/type-applicant-stage")
    @Operation(summary = "Update leave type applicant stage")
    public HumanResourceLeaveTypeApplicantStage update(@RequestBody CreateLeaveTypeApplicantStage createLeaveTypeApplicantStage) {
        return humanResourceLeaveTypeApplicantStageService.update(createLeaveTypeApplicantStage);
    }

    @GetMapping("/type-applicant-stage/all")
    @Operation(summary = "Get all leave type applicant stages")
    public Collection<HumanResourceLeaveTypeApplicantStage> getAll() {
        return humanResourceLeaveTypeApplicantStageService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/type-applicant-stage")
    @Operation(summary = "Get all leave type applicant stages with pagination")
    public Page<HumanResourceLeaveTypeApplicantStage> getAllPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        PageRequest pageRequest = PageRequest.of(page, size, sorting);
        return humanResourceLeaveTypeApplicantStageService.findAllAndDeletedIsFalse(pageRequest, searchQuery);
    }

    @GetMapping("/type-applicant-stage/{id}")
    @Operation(summary = "Get leave type applicant stage by ID")
    public HumanResourceLeaveTypeApplicantStage getById(@PathVariable long id) {
        return humanResourceLeaveTypeApplicantStageService.findById(id);
    }

    @PutMapping("/type-applicant-stage/{id}/status")
    @Operation(summary = "Activate or deactivate leave type applicant stage")
    public HumanResourceLeaveTypeApplicantStage activateOrDeactivate(@PathVariable long id, @RequestParam boolean status) {
        return humanResourceLeaveTypeApplicantStageService.activateOrDeactivate(id, status);
    }

    @DeleteMapping("/type-applicant-stage/{id}/soft")
    @Operation(summary = "Soft delete leave type applicant stage")
    public void softDelete(@PathVariable long id) {
        humanResourceLeaveTypeApplicantStageService.pseudoDelete(id);
    }

    @DeleteMapping("/type-applicant-stage/{id}")
    @Operation(summary = "Hard delete leave type applicant stage")
    public void hardDelete(@PathVariable long id) {
        humanResourceLeaveTypeApplicantStageService.delete(id);
    }
}
