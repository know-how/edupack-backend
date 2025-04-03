package com.edupack.Recruitment.context.Repositories;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 15/11/2022
 */
@Repository
public interface RecruitmentApplicantDetailRepository extends BaseDao<RecruitmentApplicantDetail> {
    boolean existsByEmailAndVacanciesId(String email, long vacantId);
    boolean existsByEmailAndIdIsNot(String email, long vacantId);

    RecruitmentApplicantDetail findByNationalId(String nationalId);

//    Collection<RecruitmentApplicantDetail> findAllByVacancy(RecruitmentJobVacant vacant);
}
