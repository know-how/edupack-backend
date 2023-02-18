package com.edupack.Recruitment.context.repositories;

import com.edupack.Recruitment.context.models.RecruitmentJobVacant;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 15/11/2022
 */
@Repository
public interface RecruitmentJobVacantRepository extends BaseDao<RecruitmentJobVacant> {
    boolean existsByTitleAndSubDepartment(String title, long subDepartment);
    boolean existsByTitleAndIdIsNot(String title, long id);
}
