package com.edupack.Recruitment.context.services;

import com.edupack.Recruitment.context.Models.RecruitmentApprovalStageHistory;
import com.edupack.Recruitment.context.services.DTO.ApplicantJobVacantStageHistory;
import com.edupack.Recruitment.context.services.commands.CreateRecruitmentApprovalStageHistory;
import com.edupack.commons.service.DomainService;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Recruitment.context.services
 * @DATE : 02/11/2025
 */
public interface RecruitmentApprovalStageHistoryService extends DomainService<RecruitmentApprovalStageHistory, CreateRecruitmentApprovalStageHistory, CreateRecruitmentApprovalStageHistory> {
    Collection<RecruitmentApprovalStageHistory> getStageHistories(Long applicantId, Long vacantId);
    ApplicantJobVacantStageHistory getApplicantJobVacantStageHistories(Long applicantId, Long vacantId);
    RecruitmentApprovalStageHistory getApplicantJobVacantStageLatestHistory(Long applicantId, Long vacantId);
}
