package com.edupack.Leave.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveApprovalStage;
import com.edupack.Leave.context.services.HumanResourceLeaveApprovalStageService;
import com.edupack.commons.jpa.commands.CreateStage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.api
 * @DATE : 01/24/2025
 */
@RestController
@Tag(name = "Human Resource Leave")
@RequestMapping("/v1/hr/leave")
public class HumanResourceLeaveApprovalStageController {
    private final HumanResourceLeaveApprovalStageService humanResourceLeaveApprovalStageService;

    public HumanResourceLeaveApprovalStageController(HumanResourceLeaveApprovalStageService humanResourceLeaveApprovalStageService) {
        this.humanResourceLeaveApprovalStageService = humanResourceLeaveApprovalStageService;
    }

    @PostMapping("/create-applicant-approval-stage")
    @Operation(summary = "Create Job applicant approval stage")
    public HumanResourceLeaveApprovalStage createApplicantStage(@RequestBody CreateStage createStage) {
        return humanResourceLeaveApprovalStageService.create(createStage);
    }

    @PostMapping("/set-leave-approval-stage-priority")
    @Operation(summary = "Set Job applicant approval stage")
    public Object setApplicantStagePriority(@RequestBody List<Arrays> priority) {
        return humanResourceLeaveApprovalStageService.setPriorities(priority);
    }

    @GetMapping("/get-all-leave-approval-stages")
    @Operation(summary = "Get all Job applicant approval stage")
    public Collection<HumanResourceLeaveApprovalStage> getAllRecruitmentApprovalStages(){
        return humanResourceLeaveApprovalStageService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/get-all-leave-stages-by-priority")
    @Operation(summary = "Get Recruitment Approval Stages by priority stages")
    public Page<HumanResourceLeaveApprovalStage> getAll(@PageableDefault(sort = "priority") Pageable pageable,
                                                          @RequestParam(required = false) String search) {
        return humanResourceLeaveApprovalStageService.findAll(pageable, search);
    }

    @Operation(summary = "Activate/Deactivate Recruitment Approval stage")
    @GetMapping("/activate-leave-approval-stage/{stageId}/{status}")
    public HumanResourceLeaveApprovalStage activateRecruitmentApprovalStage(
            @PathVariable("stageId") Long stageId,
            @PathVariable("status") boolean status) {
        return humanResourceLeaveApprovalStageService.activateOrDeactivate(stageId, status);
    }

    @DeleteMapping("/delete-approval-stage/{stageId}")
    @Operation(summary = "Permanently Delete stage")
    public HumanResourceLeaveApprovalStage delete(@PathVariable long stageId) {
        humanResourceLeaveApprovalStageService.delete(stageId);
        return null;
    }

    @DeleteMapping("/soft-delete-leave-approval-stage/{stageId}")
    @Operation(summary = "Delete applicant approval stage")
    public HumanResourceLeaveApprovalStage softDelete(@PathVariable long stageId) {
        humanResourceLeaveApprovalStageService.pseudoDelete(stageId);
        return null;
    }
}
