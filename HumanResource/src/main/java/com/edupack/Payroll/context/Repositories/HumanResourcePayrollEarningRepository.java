package com.edupack.Payroll.context.Repositories;

import com.edupack.Payroll.context.Models.HumanResourcePayrollEarning;
import com.edupack.commons.jpa.BaseDao;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.Repositories
 * @Date 25/09/2023
 */
public interface HumanResourcePayrollEarningRepository extends BaseDao<HumanResourcePayrollEarning> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);

    List<HumanResourcePayrollEarning> findByIdIn(List<Long> ids);
}
