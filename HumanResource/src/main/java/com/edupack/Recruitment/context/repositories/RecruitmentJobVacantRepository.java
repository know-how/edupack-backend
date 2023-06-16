package com.edupack.Recruitment.context.repositories;

import com.edupack.Recruitment.context.models.RecruitmentJobVacant;
import com.edupack.commons.jpa.BaseDao;
import com.edupack.hr.context.models.HumanResourceDesignation;
import com.edupack.hr.context.models.HumanResourceSubDepartment;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 15/11/2022
 */
@Repository
public interface RecruitmentJobVacantRepository extends BaseDao<RecruitmentJobVacant> {
    boolean existsByDesignationAndSubDepartment(HumanResourceDesignation designation, HumanResourceSubDepartment subDepartment);
    boolean existsByDesignationAndIdIsNot(long designation, long id);
}
