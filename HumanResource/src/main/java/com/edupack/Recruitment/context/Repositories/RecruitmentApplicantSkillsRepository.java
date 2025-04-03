package com.edupack.Recruitment.context.Repositories;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantSkill;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 3/3/2023
 */
@Repository
public interface RecruitmentApplicantSkillsRepository extends BaseDao<RecruitmentApplicantSkill> {
    boolean existsBySkillAndApplicantId(String skill, long applicantId);
    boolean existsBySkillAndIdIsNot(String skill, long applicantId);
}
