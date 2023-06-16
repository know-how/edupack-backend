package com.edupack.Recruitment.context.repositories;

import com.edupack.Recruitment.context.models.RecruitmentApplicantEducation;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 3/3/2023
 */
@Repository
public interface RecruitmentApplicantEducationRepository extends BaseDao<RecruitmentApplicantEducation> {
    boolean existsBySchoolAndApplicantId(String school, long applicantId);
    boolean existsBySchoolAndIdIsNot(String school, long applicantId);
}
