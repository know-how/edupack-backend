package com.edupack.Leave.context.Repositories;

import com.edupack.Leave.context.Models.HumanResourceLeaveApplication;
import com.edupack.Leave.context.Models.HumanResourceLeaveApprovalStageHistory;
import com.edupack.Leave.context.Models.HumanResourceLeaveType;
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
 * @Package : com.edupack.Leave.context.Repositories
 * @DATE : 01/24/2025
 */
@Repository
public interface HumanResourceLeaveApprovalStageHistoryRepository extends BaseDao<HumanResourceLeaveApprovalStageHistory> {
    Collection<HumanResourceLeaveApprovalStageHistory> findAllByLeaveApplicationAndLeaveType(HumanResourceLeaveApplication applicant, HumanResourceLeaveType leaveType);
    Optional<HumanResourceLeaveApprovalStageHistory> findFirstByLeaveApplication_IdAndLeaveType_IdOrderByIdDesc(Long applicantId, Long vacantId);
}
