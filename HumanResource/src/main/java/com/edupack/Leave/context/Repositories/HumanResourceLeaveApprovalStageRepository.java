package com.edupack.Leave.context.Repositories;

import com.edupack.Leave.context.Models.HumanResourceLeaveApprovalStage;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Repositories
 * @Date 15/09/2023
 */
@Repository
public interface HumanResourceLeaveApprovalStageRepository extends BaseDao<HumanResourceLeaveApprovalStage> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, long id);

    HumanResourceLeaveApprovalStage findByPriority(int priority);

    @Query(value = "Select min(priority) FROM ProcurementRequisitionStage")
    public Integer min();

    @Query(value = "Select max(priority) FROM ProcurementRequisitionStage")
    public Integer max();
}
