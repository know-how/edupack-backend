package com.edupack.Recruitment.context.Repositories;

import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.commons.jpa.BaseDao;
import com.edupack.Hr.context.Models.HumanResourceDesignation;
import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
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
    boolean existsByDesignationAndIdIsNot(HumanResourceDesignation designation, Long id);
}
