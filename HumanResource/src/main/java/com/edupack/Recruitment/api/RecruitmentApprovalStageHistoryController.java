package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApprovalStageHistory;
import com.edupack.Recruitment.context.services.DTO.ApplicantJobVacantStageHistory;
import com.edupack.Recruitment.context.services.RecruitmentApprovalStageHistoryService;
import com.edupack.Recruitment.context.services.commands.CreateRecruitmentApprovalStageHistory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Recruitment.api
 * @DATE : 02/12/2025
 */
@RestController
@Tag(name = "Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApprovalStageHistoryController {
    private final RecruitmentApprovalStageHistoryService recruitmentApprovalStageHistoryService;

    public RecruitmentApprovalStageHistoryController(RecruitmentApprovalStageHistoryService recruitmentApprovalStageHistoryService) {
        this.recruitmentApprovalStageHistoryService = recruitmentApprovalStageHistoryService;
    }

    @PostMapping("/create-applicant-approval-stage-history")
    @Operation(summary = "Create Job applicant approval stage history")
    public RecruitmentApprovalStageHistory createApplicantStage(@RequestBody CreateRecruitmentApprovalStageHistory createRecruitmentApprovalStageHistory) {
        return recruitmentApprovalStageHistoryService.create(createRecruitmentApprovalStageHistory);
    }

    @GetMapping("/get-all-recruitment-approval-stage-histories/{applicantId}/{vacantId}")
    @Operation(summary = "Get all Job applicant approval stage histories")
    public Collection<RecruitmentApprovalStageHistory> getAllRecruitmentApprovalStageHistories(@PathVariable long applicantId, @PathVariable long vacantId) {
        return recruitmentApprovalStageHistoryService.getStageHistories(applicantId,vacantId);
    }

    @GetMapping("/get-applicant-vacant-stage-and-histories/{applicantId}/{vacantId}")
    @Operation(summary = "Get applicant job stage")
    public ApplicantJobVacantStageHistory getApplicantJobVacantStageHistories(@PathVariable long applicantId, @PathVariable long vacantId) {
        return recruitmentApprovalStageHistoryService.getApplicantJobVacantStageHistories(applicantId,vacantId);
    }

    @GetMapping("/get-applicant-vacant-latest-stage-history/{applicantId}/{vacantId}")
    @Operation(summary = "Get latest job stage history")
    public RecruitmentApprovalStageHistory getApplicantJobVacantStageLatestHistory(@PathVariable long applicantId, @PathVariable long vacantId) {
        return recruitmentApprovalStageHistoryService.getApplicantJobVacantStageLatestHistory(applicantId,vacantId);
    }
}
