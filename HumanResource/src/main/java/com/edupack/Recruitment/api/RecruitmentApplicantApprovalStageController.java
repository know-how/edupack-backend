package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.Recruitment.context.services.RecruitmentApplicantApprovalStageService;
import com.edupack.commons.jpa.commands.CreateStage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
@Api("Human Resource Recruitment Application Approval Stage")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantApprovalStageController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantApprovalStageService recruitmentApplicantApprovalStageService;

    public RecruitmentApplicantApprovalStageController(RecruitmentApplicantApprovalStageService recruitmentApplicantApprovalStageService) {
        this.recruitmentApplicantApprovalStageService = recruitmentApplicantApprovalStageService;
    }

    @PostMapping("/create-applicant-approval-stage")
    @ApiOperation("Create Job applicant approval stage")
    public RecruitmentApplicantApprovalStage createApplicantStage(@RequestBody CreateStage createStage) {
        return recruitmentApplicantApprovalStageService.create(createStage);
    }

    @PostMapping("/set-applicant-approval-stage-priority")
    @ApiOperation("Set Job applicant approval stage")
    public Object setApplicantStagePriority(@RequestBody List<Arrays> priority) {
        return recruitmentApplicantApprovalStageService.setPriorities(priority);
    }

    @GetMapping("/get-all-recruitment-approval-stages")
    @ApiOperation("Get all Job applicant approval stage")
    public Collection<RecruitmentApplicantApprovalStage> getAllRecruitmentApprovalStages(){
        return recruitmentApplicantApprovalStageService.findAll();
    }

    @GetMapping("/get-all-recruitment-stages-by-priority")
    @ApiOperation("Get Recruitment Approval Stages by priority stages")
    public Page<RecruitmentApplicantApprovalStage> getAll(@PageableDefault(sort = "priority") Pageable pageable,
                                       @RequestParam(required = false) String search) {
        return recruitmentApplicantApprovalStageService.findAll(pageable, search);
    }

    @DeleteMapping("/delete-approval-stage/{stageId}")
    @ApiOperation("Permanently Delete stage")
    public RecruitmentApplicantApprovalStage delete(@PathVariable long stageId) {
        recruitmentApplicantApprovalStageService.delete(stageId);
        return null;
    }

    @DeleteMapping("/soft-delete-approval-stage/{stageId}")
    @ApiOperation("Delete applicant stage")
    public RecruitmentApplicantApprovalStage softDelete(@PathVariable long stageId) {
        recruitmentApplicantApprovalStageService.pseudoDelete(stageId);
        return null;
    }
}
 