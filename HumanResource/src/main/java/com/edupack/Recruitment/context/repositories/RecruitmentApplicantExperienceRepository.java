package com.edupack.Recruitment.context.repositories;

import com.edupack.Recruitment.context.models.RecruitmentApplicantExperience;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 5/3/2023
 */
@Repository
public interface RecruitmentApplicantExperienceRepository extends BaseDao<RecruitmentApplicantExperience> {
    boolean existsByCompanyAndApplicantId(String company, long applicantId);
    boolean existsByCompanyAndApplicantIdAndIdIsNot(String company,long applicantId, long id);
}
