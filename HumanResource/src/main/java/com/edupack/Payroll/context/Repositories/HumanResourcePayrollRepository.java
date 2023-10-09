package com.edupack.Payroll.context.Repositories;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeBaseSalary;
import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Date;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.Repositories
 * @Date 25/09/2023
 */
@Repository
public interface HumanResourcePayrollRepository extends BaseDao<HumanResourcePayroll> {
    boolean existsByBaseSalaryAndEmployeeAndCreatedDate(HumanResourceEmployeeBaseSalary baseSalary, HumanResourceEmployee employee, Date createdDate);
}
