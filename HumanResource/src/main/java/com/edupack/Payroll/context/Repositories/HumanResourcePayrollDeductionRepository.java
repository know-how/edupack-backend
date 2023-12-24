package com.edupack.Payroll.context.Repositories;

import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.Repositories
 * @Date 25/09/2023
 */
@Repository
public interface HumanResourcePayrollDeductionRepository extends BaseDao<HumanResourcePayrollDeduction> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);

    List<HumanResourcePayrollDeduction> findByIdIn(List<Long> ids);
}
