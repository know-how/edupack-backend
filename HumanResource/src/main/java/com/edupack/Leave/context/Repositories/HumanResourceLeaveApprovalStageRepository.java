package com.edupack.Leave.context.Repositories;

import com.edupack.Leave.context.Models.HumanResourceLeaveApprovalStage;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.commons.jpa.BaseDao;
import com.edupack.commons.jpa.Models.Stages;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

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

    Optional<HumanResourceLeaveApprovalStage> findByPriority(int priority);

    @Query(value = "Select min(priority) FROM HumanResourceLeaveApprovalStage ")
    public Integer min();

    @Query(value = "Select max(priority) FROM HumanResourceLeaveApprovalStage")
    public Integer max();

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
    Optional<HumanResourceLeaveApprovalStage> findFirstByPriorityGreaterThanOrderByPriorityAsc(Integer currentPriority);

    /**
     * Finds the previous stage with a priority lower than the given priority, ordered by priority descending.
     *
     * @param currentPriority The current priority.
     * @return The previous stage, or null if none exists.
     */
    Optional<HumanResourceLeaveApprovalStage> findFirstByPriorityLessThanOrderByPriorityDesc(Integer currentPriority);
}
