package com.edupack.Leave.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveApprovalStageHistory;
import com.edupack.Leave.context.services.DTO.LeaveApplicationStageHistory;
import com.edupack.Leave.context.services.HumanResourceLeaveApprovalStageHistoryService;
import com.edupack.Leave.context.services.commands.CreateLeaveApprovalStageHistory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.api
 * @DATE : 05/27/2025
 */
@RestController
@Tag(name = "Human Resource Leave")
@RequestMapping("/v1/hr/leave")
public class HumanResourceLeaveApprovalStageHistoryController {
    private final HumanResourceLeaveApprovalStageHistoryService humanResourceLeaveApprovalStageHistoryService;

    public HumanResourceLeaveApprovalStageHistoryController(HumanResourceLeaveApprovalStageHistoryService humanResourceLeaveApprovalStageHistoryService) {
        this.humanResourceLeaveApprovalStageHistoryService = humanResourceLeaveApprovalStageHistoryService;
    }

    @PostMapping("/create-leave-approval-stage-history")
    @Operation(summary = "Create Leave approval stage history")
    public HumanResourceLeaveApprovalStageHistory createLeaveApprovalStageHistory(@RequestBody CreateLeaveApprovalStageHistory createLeaveApprovalStageHistory) {
        return humanResourceLeaveApprovalStageHistoryService.create(createLeaveApprovalStageHistory);
    }

    @GetMapping("/get-all-leave-approval-stage-histories/{applicantId}/{leaveId}")
    @Operation(summary = "Get all Leave application approval stage histories")
    public Collection<HumanResourceLeaveApprovalStageHistory> getAllLeaveApprovalStageHistories(@PathVariable long applicantId, @PathVariable long leaveId) {
        return humanResourceLeaveApprovalStageHistoryService.getStageHistories(applicantId,leaveId);
    }

    @GetMapping("/get-applicant-leave-stage-and-histories/{applicantId}/{vacantId}")
    @Operation(summary = "Get applicant job stage")
    public LeaveApplicationStageHistory getApplicantJobVacantStageHistories(@PathVariable long applicantId, @PathVariable long leaveId) {
        return humanResourceLeaveApprovalStageHistoryService.getApplicationLeaveTypeStageHistories(applicantId,leaveId);
    }

    @GetMapping("/get-applicant-leave-latest-stage-history/{applicantId}/{vacantId}")
    @Operation(summary = "Get latest leave stage history")
    public HumanResourceLeaveApprovalStageHistory getApplicantJobVacantStageLatestHistory(@PathVariable long applicantId, @PathVariable long vacantId) {
        return humanResourceLeaveApprovalStageHistoryService.getApplicationLeaveStageLatestHistory(applicantId,vacantId);
    }
}
