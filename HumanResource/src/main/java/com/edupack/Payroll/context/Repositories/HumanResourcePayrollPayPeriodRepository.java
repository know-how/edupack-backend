package com.edupack.Payroll.context.Repositories;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Repositories
 * @DATE : 01/22/2025
 */
@Repository
public interface HumanResourcePayrollPayPeriodRepository extends BaseDao<HumanResourcePayrollPayPeriod> {
    Optional<HumanResourcePayrollPayPeriod> findByPayDate(LocalDate payDate);
}
