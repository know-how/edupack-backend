package com.edupack.Leave.context.services;

import com.edupack.Leave.context.Models.HumanResourceLeaveApprovalStageHistory;
import com.edupack.Leave.context.Models.HumanResourceLeaveTypeApplicantStage;
import com.edupack.Leave.context.services.DTO.LeaveApplicationStageHistory;
import com.edupack.Leave.context.services.commands.CreateLeaveApprovalStageHistory;
import com.edupack.Recruitment.context.Models.RecruitmentApprovalStageHistory;
import com.edupack.Recruitment.context.services.DTO.ApplicantJobVacantStageHistory;
import com.edupack.commons.service.DomainService;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.services
 * @DATE : 05/27/2025
 */
public interface HumanResourceLeaveApprovalStageHistoryService extends DomainService<HumanResourceLeaveApprovalStageHistory, CreateLeaveApprovalStageHistory,CreateLeaveApprovalStageHistory> {
    Collection<HumanResourceLeaveApprovalStageHistory> getStageHistories(Long applicantId, Long leaveId);
    LeaveApplicationStageHistory getApplicationLeaveTypeStageHistories(Long applicantId, Long leaveId);
    HumanResourceLeaveApprovalStageHistory getApplicationLeaveStageLatestHistory(Long applicantId, Long leaveId);
}
