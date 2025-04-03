package com.edupack.Recruitment.context.Repositories;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantJobVacantStage;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Recruitment.context.Repositories
 * @DATE : 03/18/2025
 */
@Repository
public interface RecruitmentApplicantJobVacantStageRepository extends BaseDao<RecruitmentApplicantJobVacantStage> {
    /**
     * Finds the first RecruitmentApplicantJobVacantStage entity associated with a given RecruitmentApplicantDetail and RecruitmentJobVacant.
     * Useful if you expect only one result.
     *
     * @param applicantDetail The RecruitmentApplicantDetail to search for.
     * @param vacant The RecruitmentJobVacant to search for.
     * @return The first RecruitmentApplicantJobVacantStage entity matching the criteria, or null if none is found.
     */
    Optional<RecruitmentApplicantJobVacantStage> findFirstByApplicantDetailAndVacant(RecruitmentApplicantDetail applicantDetail, RecruitmentJobVacant vacant);
}
