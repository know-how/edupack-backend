package com.edupack.Recruitment.context.Repositories;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.Models.RecruitmentApprovalStageHistory;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Recruitment.context.Repositories
 * @DATE : 02/11/2025
 */
@Repository
public interface RecruitmentApprovalStageHistoryRepository extends BaseDao<RecruitmentApprovalStageHistory> {
    Collection<RecruitmentApprovalStageHistory> findAllByApplicantAndVacant(RecruitmentApplicantDetail applicant, RecruitmentJobVacant vacant);
    Optional<RecruitmentApprovalStageHistory> findFirstByApplicant_IdAndVacant_IdOrderByIdDesc(Long applicantId, Long vacantId);
}
