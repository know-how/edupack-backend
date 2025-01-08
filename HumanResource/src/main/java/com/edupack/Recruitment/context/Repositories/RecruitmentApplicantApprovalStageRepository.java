package com.edupack.Recruitment.context.Repositories;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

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

    Optional<RecruitmentApplicantApprovalStage> findByPriority(int priority);

    @Query(value = "Select min(priority) FROM RecruitmentApplicantApprovalStage")
    public Integer min();

    @Query(value = "Select max(priority) FROM RecruitmentApplicantApprovalStage")
    public Integer max();
}
