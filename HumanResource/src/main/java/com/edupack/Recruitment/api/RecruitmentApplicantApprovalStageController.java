package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.Recruitment.context.Models.RecruitmentJobCategory;
import com.edupack.Recruitment.context.services.RecruitmentApplicantApprovalStageService;
import com.edupack.commons.jpa.commands.CreateStage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 5/3/2023
 */
@RestController
@Tag(name = "Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantApprovalStageController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantApprovalStageService recruitmentApplicantApprovalStageService;

    public RecruitmentApplicantApprovalStageController(RecruitmentApplicantApprovalStageService recruitmentApplicantApprovalStageService) {
        this.recruitmentApplicantApprovalStageService = recruitmentApplicantApprovalStageService;
    }

    @PostMapping("/create-applicant-approval-stage")
    @Operation(summary = "Create Job applicant approval stage")
    public RecruitmentApplicantApprovalStage createApplicantStage(@RequestBody CreateStage createStage) {
        return recruitmentApplicantApprovalStageService.create(createStage);
    }

    @PostMapping("/set-applicant-approval-stage-priority")
    @Operation(summary = "Set Job applicant approval stage")
    public Object setApplicantStagePriority(@RequestBody List<Arrays> priority) {
        return recruitmentApplicantApprovalStageService.setPriorities(priority);
    }

    @GetMapping("/get-all-recruitment-approval-stages")
    @Operation(summary = "Get all Job applicant approval stage")
    public Collection<RecruitmentApplicantApprovalStage> getAllRecruitmentApprovalStages(){
        return recruitmentApplicantApprovalStageService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/get-all-recruitment-stages-by-priority")
    @Operation(summary = "Get Recruitment Approval Stages by priority stages")
    public Page<RecruitmentApplicantApprovalStage> getAll(@PageableDefault(sort = "priority") Pageable pageable,
                                       @RequestParam(required = false) String search) {
        return recruitmentApplicantApprovalStageService.findAll(pageable, search);
    }

    @GetMapping("/get-final-recruitment-stage-by-priority")
    @Operation(summary = "Get Recruitment Approval Stages by priority stages")
    public RecruitmentApplicantApprovalStage getFinalStage() {
        return recruitmentApplicantApprovalStageService.getFinalStage();
    }

    @Operation(summary = "Activate/Deactivate Recruitment Approval stage")
    @GetMapping("/activate-recruitment-approval-stage/{stageId}/{status}")
    public RecruitmentApplicantApprovalStage activateRecruitmentApprovalStage(
            @PathVariable("stageId") Long stageId,
            @PathVariable("status") boolean status) {
        return recruitmentApplicantApprovalStageService.activateOrDeactivate(stageId, status);
    }

    @DeleteMapping("/delete-approval-stage/{stageId}")
    @Operation(summary = "Permanently Delete stage")
    public RecruitmentApplicantApprovalStage delete(@PathVariable long stageId) {
        recruitmentApplicantApprovalStageService.delete(stageId);
        return null;
    }

    @DeleteMapping("/soft-delete-recruitment-approval-stage/{stageId}")
    @Operation(summary = "Delete applicant approval stage")
    public RecruitmentApplicantApprovalStage softDelete(@PathVariable long stageId) {
        recruitmentApplicantApprovalStageService.pseudoDelete(stageId);
        return null;
    }
}
 