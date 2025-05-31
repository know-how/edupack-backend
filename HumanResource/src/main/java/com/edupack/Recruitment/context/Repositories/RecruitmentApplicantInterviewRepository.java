package com.edupack.Recruitment.context.Repositories;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantInterview;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 5/3/2023
 */
@Repository
public interface RecruitmentApplicantInterviewRepository extends BaseDao<RecruitmentApplicantInterview> {
    /* Created by knowhow on 5/3/2023 */
    boolean existsByApplicantIdAndEmployeeIdAndVacantId(long applicantId, long creatorId, long vacantId);
    boolean existsByApplicantIdAndEmployeeIdAndIdIsNot(long applicantId, long creatorId, long id);
    Collection<RecruitmentApplicantInterview> findAllByApplicantIdAndVacantId(long applicantId, long creatorId);
}
 