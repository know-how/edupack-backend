package com.edupack.Hr.context.Repositories;

import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupac.Repositories
 * @Date 5/11/2022
 */
@Repository
public interface HumanResourceSubDepartmentRepository extends BaseDao<HumanResourceSubDepartment> {

    boolean existsByNameAndCode(String name, String code);

    boolean  existsByNameAndIdIsNot(String name, long id);
}
