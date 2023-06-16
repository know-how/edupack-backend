package com.edupack.Recruitment.context.repositories;

import com.edupack.Recruitment.context.models.RecruitmentApplicantInterview;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 5/3/2023
 */
@Repository
public interface RecruitmentApplicantInterviewRepository extends BaseDao<RecruitmentApplicantInterview> {
    /* Created by knowhow on 5/3/2023 */
    boolean existsByApplicantIdAndCreatedBy(long applicantId, long creatorId);
    boolean existsByApplicantIdAndCreatedByAndIdIsNot(long applicantId, long creatorId, long id);
}
 