package com.edupack.Payroll.context.Repositories;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayComponent;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Repositories
 * @DATE : 01/22/2025
 */
@Repository
public interface HumanResourcePayrollPayComponentRepository extends BaseDao<HumanResourcePayrollPayComponent> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);
}
