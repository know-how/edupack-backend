package com.edupack.Recruitment.context.Repositories;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 5/3/2023
 */
@Repository
public interface RecruitmentApplicantApprovalStageRepository extends BaseDao<RecruitmentApplicantApprovalStage> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, long id);

    RecruitmentApplicantApprovalStage findByPriority(int priority);

    @Query(value = "Select min(priority) FROM ProcurementRequisitionStage")
    public Integer min();

    @Query(value = "Select max(priority) FROM ProcurementRequisitionStage")
    public Integer max();
}
