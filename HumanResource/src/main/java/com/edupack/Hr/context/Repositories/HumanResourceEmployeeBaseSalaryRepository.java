package com.edupack.Hr.context.Repositories;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeBaseSalary;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Hr.context.Repositories
 * @Date 25/09/2023
 */
@Repository
public interface HumanResourceEmployeeBaseSalaryRepository extends BaseDao<HumanResourceEmployeeBaseSalary> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);
}
