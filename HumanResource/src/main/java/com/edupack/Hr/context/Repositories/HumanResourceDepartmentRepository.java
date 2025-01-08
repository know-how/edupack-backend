package com.edupack.Hr.context.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.Hr.context.Models.HumanResourceDepartment;
import org.springframework.stereotype.Repository;

import java.util.Optional;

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

    Optional<HumanResourceDepartment> findByCode(String code);
}
