package com.edupack.Recruitment.context.Repositories;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantCertificates;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 3/3/2023
 */
@Repository
public interface RecruitmentApplicantCertificatesRepository extends BaseDao<RecruitmentApplicantCertificates> {
    boolean existsByName(String name);
    boolean existsByCertificateAndIdIsNot(String certificate, long id);
}
