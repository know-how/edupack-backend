package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApprovalStageHistory;
import com.edupack.Recruitment.context.services.DTO.ApplicantJobVacantStageHistory;
import com.edupack.Recruitment.context.services.RecruitmentApprovalStageHistoryService;
import com.edupack.Recruitment.context.services.commands.CreateRecruitmentApprovalStageHistory;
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
 * @Package : com.edupack.Recruitment.api
 * @DATE : 02/12/2025
 */
@RestController
@Tag(name = "Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment/approval-stage-histories")
public class RecruitmentApprovalStageHistoryController {
    private final RecruitmentApprovalStageHistoryService recruitmentApprovalStageHistoryService;

    public RecruitmentApprovalStageHistoryController(RecruitmentApprovalStageHistoryService recruitmentApprovalStageHistoryService) {
        this.recruitmentApprovalStageHistoryService = recruitmentApprovalStageHistoryService;
    }

    /* Approval Stage Histories */
    @PostMapping("/create-approval-stage-history")
    @Operation(summary = "Create Approval Stage History")
    public RecruitmentApprovalStageHistory createApprovalStageHistory(@RequestBody CreateRecruitmentApprovalStageHistory createRecruitmentApprovalStageHistory) {
        return recruitmentApprovalStageHistoryService.create(createRecruitmentApprovalStageHistory);
    }

    @PutMapping("/update-approval-stage-history/{historyId}")
    @Operation(summary = "Update Approval Stage History")
    public RecruitmentApprovalStageHistory updateApprovalStageHistory(@RequestBody CreateRecruitmentApprovalStageHistory updateHistoryContext, @PathVariable long historyId) {
        updateHistoryContext.setId(historyId);
        return recruitmentApprovalStageHistoryService.update(updateHistoryContext);
    }

    @GetMapping("/all-approval-stage-histories")
    @Operation(summary = "Get All Approval Stage Histories")
    public Collection<RecruitmentApprovalStageHistory> getAllApprovalStageHistories() {
        return recruitmentApprovalStageHistoryService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-approval-stage-histories-pageable")
    @Operation(summary = "Get All Approval Stage Histories Pageable")
    public Page<RecruitmentApprovalStageHistory> getAllApprovalStageHistoriesPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        if (sort.length > 2) {
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }
        Pageable pageable = PageRequest.of(page, size, sorting);
        return recruitmentApprovalStageHistoryService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/activate-approval-stage-history/{historyId}/{status}")
    @Operation(summary = "Activate/Deactivate Approval Stage History")
    public RecruitmentApprovalStageHistory activateApprovalStageHistory(
            @PathVariable("historyId") Long historyId,
            @PathVariable("status") boolean status) {
        return recruitmentApprovalStageHistoryService.activateOrDeactivate(historyId, status);
    }

    @GetMapping("/get-approval-stage-history-by-id/{historyId}")
    @Operation(summary = "Get Approval Stage History by ID")
    public RecruitmentApprovalStageHistory getApprovalStageHistoryById(@PathVariable long historyId) {
        return recruitmentApprovalStageHistoryService.findById(historyId);
    }

    @DeleteMapping("/delete-approval-stage-history/{historyId}")
    @Operation(summary = "Permanently Delete Approval Stage History")
    public void deleteApprovalStageHistory(@PathVariable long historyId) {
        recruitmentApprovalStageHistoryService.delete(historyId);
    }

    @DeleteMapping("/soft-delete-approval-stage-history/{historyId}")
    @Operation(summary = "Soft Delete Approval Stage History")
    public void softDeleteApprovalStageHistory(@PathVariable long historyId) {
        recruitmentApprovalStageHistoryService.pseudoDelete(historyId);
    }
    /* End Approval Stage Histories */

    // The existing methods are kept as they perform specific, non-CRUD operations
    @GetMapping("/get-all-recruitment-approval-stage-histories/{applicantId}/{vacantId}")
    @Operation(summary = "Get all Job applicant approval stage histories")
    public Collection<RecruitmentApprovalStageHistory> getAllRecruitmentApprovalStageHistories(@PathVariable long applicantId, @PathVariable long vacantId) {
        return recruitmentApprovalStageHistoryService.getStageHistories(applicantId, vacantId);
    }

    @GetMapping("/get-applicant-vacant-stage-and-histories/{applicantId}/{vacantId}")
    @Operation(summary = "Get applicant job stage")
    public ApplicantJobVacantStageHistory getApplicantJobVacantStageHistories(@PathVariable long applicantId, @PathVariable long vacantId) {
        return recruitmentApprovalStageHistoryService.getApplicantJobVacantStageHistories(applicantId, vacantId);
    }

    @GetMapping("/get-applicant-vacant-latest-stage-history/{applicantId}/{vacantId}")
    @Operation(summary = "Get latest job stage history")
    public RecruitmentApprovalStageHistory getApplicantJobVacantStageLatestHistory(@PathVariable long applicantId, @PathVariable long vacantId) {
        return recruitmentApprovalStageHistoryService.getApplicantJobVacantStageLatestHistory(applicantId, vacantId);
    }
}