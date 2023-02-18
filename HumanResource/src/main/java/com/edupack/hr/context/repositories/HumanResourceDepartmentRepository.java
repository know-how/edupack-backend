package com.edupack.hr.context.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hr.context.models.HumanResourceDepartment;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.repositories
 * @Date 14/11/2022
 */

@Repository
public interface HumanResourceDepartmentRepository extends BaseDao<HumanResourceDepartment> {
    boolean existsByName(String name);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdIsNot(String code, long id);
}
