package com.edupack.Payroll.context.Repositories;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayRate;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Repositories
 * @DATE : 01/22/2025
 */
@Repository
public interface HumanResourcePayrollPayRateRepository extends BaseDao<HumanResourcePayrollPayRate> {
    Optional<HumanResourcePayrollPayRate> findFirstByEmployeeIdAndActiveIsTrueOrderByEffectiveDateDesc(Long employeeId);
}
