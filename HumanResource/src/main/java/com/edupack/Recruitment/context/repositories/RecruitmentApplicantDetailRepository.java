package com.edupack.Recruitment.context.repositories;

import com.edupack.Recruitment.context.models.RecruitmentApplicantDetail;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 15/11/2022
 */
@Repository
public interface RecruitmentApplicantDetailRepository extends BaseDao<RecruitmentApplicantDetail> {
    boolean existsByEmailAndVacantId(String email, long vacantId);
    boolean existsByEmailAndIdIsNot(String email, long vacantId);
}
