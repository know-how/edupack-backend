package com.edupack.Payroll.context.Repositories;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.Models.HumanResourcePayrollContribution;
import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayComponent;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Repositories
 * @DATE : 01/22/2025
 */
@Repository
public interface HumanResourcePayrollContributionRepository extends BaseDao<HumanResourcePayrollContribution> {
    List<HumanResourcePayrollContribution> findByIdIn(List<Long> ids);

    boolean existsByEmployeeAndPayComponent(HumanResourceEmployee employee, HumanResourcePayrollPayComponent payComponent);

    boolean existsByEmployeeAndPayComponentAndDeletedIsTrue(HumanResourceEmployee employee, HumanResourcePayrollPayComponent payComponent);

    Optional<HumanResourcePayrollContribution> findByEmployeeAndPayComponent(HumanResourceEmployee employee, HumanResourcePayrollPayComponent payComponent);

    @Query("SELECT DISTINCT d.employee FROM HumanResourcePayrollContribution d WHERE d.payComponent = :payComponent AND d.deleted = false")
    List<HumanResourceEmployee> findDistinctEmployeesByPayComponent(HumanResourcePayrollPayComponent payComponent);
}
