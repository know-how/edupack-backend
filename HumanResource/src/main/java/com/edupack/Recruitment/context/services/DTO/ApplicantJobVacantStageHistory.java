package com.edupack.Recruitment.context.services.DTO;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantJobVacantStage;
import com.edupack.Recruitment.context.Models.RecruitmentApprovalStageHistory;
import lombok.Data;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Recruitment.context.services.DTO
 * @DATE : 03/27/2025
 */
@Data
public class ApplicantJobVacantStageHistory {

    private RecruitmentApplicantJobVacantStage recruitmentApplicantJobVacantStage;

    private List<RecruitmentApprovalStageHistory> recruitmentApprovalStageHistoryList;
}
