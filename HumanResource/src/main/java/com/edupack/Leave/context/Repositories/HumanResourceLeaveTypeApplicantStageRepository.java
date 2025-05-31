package com.edupack.Leave.context.Repositories;

import com.edupack.Leave.context.Models.HumanResourceLeaveApplication;
import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Leave.context.Models.HumanResourceLeaveTypeApplicantStage;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.Repositories
 * @DATE : 05/27/2025
 */
@Repository
public interface HumanResourceLeaveTypeApplicantStageRepository extends BaseDao<HumanResourceLeaveTypeApplicantStage> {
    /**
     * Finds the first RecruitmentApplicantJobVacantStage entity associated with a given RecruitmentApplicantDetail and RecruitmentJobVacant.
     * Useful if you expect only one result.
     *
     * @param application The HumanResourceLeaveApplication to search for.
     * @param leave The RecruitmentJobVacant to search for.
     * @return The first RecruitmentApplicantJobVacantStage entity matching the criteria, or null if none is found.
     */
    Optional<HumanResourceLeaveTypeApplicantStage> findFirstByApplicationAndLeave(HumanResourceLeaveApplication application, HumanResourceLeaveType leave);
}
