package com.edupack.Recruitment.context.Repositories;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.commons.jpa.BaseDao;
import com.edupack.commons.jpa.Models.Stages;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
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
    Integer min();

    @Query(value = "Select max(priority) FROM RecruitmentApplicantApprovalStage")
    Integer max();

    /**
     * Finds the next stage with a priority higher than the given priority, ordered by priority ascending.
     *
     * @param currentPriority The current priority.
     * @return A list containing at most one stage (the next stage), or an empty list if none exists.
     */
    List<Stages> findByPriorityGreaterThanOrderByPriorityAsc(Integer currentPriority);

    /**
     * Finds the previous stage with a priority lower than the given priority, ordered by priority descending.
     *
     * @param currentPriority The current priority.
     * @return A list containing at most one stage (the previous stage), or an empty list if none exists.
     */
    List<Stages> findByPriorityLessThanOrderByPriorityDesc(Integer currentPriority);

    /**
     * Finds the next stage with a priority higher than the given priority, ordered by priority ascending.
     *
     * @param currentPriority The current priority.
     * @return The next stage, or null if none exists.
     */
    Optional<RecruitmentApplicantApprovalStage> findFirstByPriorityGreaterThanOrderByPriorityAsc(Integer currentPriority);

    /**
     * Finds the previous stage with a priority lower than the given priority, ordered by priority descending.
     *
     * @param currentPriority The current priority.
     * @return The previous stage, or null if none exists.
     */
    Optional<RecruitmentApplicantApprovalStage> findFirstByPriorityLessThanOrderByPriorityDesc(Integer currentPriority);
}
