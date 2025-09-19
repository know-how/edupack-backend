package com.edupack.Payroll.context.Repositories;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayComponent;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.Repositories
 * @Date 25/09/2023
 */
@Repository
public interface HumanResourcePayrollDeductionRepository extends BaseDao<HumanResourcePayrollDeduction> {

    List<HumanResourcePayrollDeduction> findByIdIn(List<Long> ids);

    boolean existsByEmployeeAndPayComponent(HumanResourceEmployee employee, HumanResourcePayrollPayComponent payComponent);

    boolean existsByEmployeeAndPayComponentAndDeletedIsTrue(HumanResourceEmployee employee, HumanResourcePayrollPayComponent payComponent);

    Optional<HumanResourcePayrollDeduction> findByEmployeeAndPayComponent(HumanResourceEmployee employee, HumanResourcePayrollPayComponent payComponent);

    @Query("SELECT DISTINCT d.employee FROM HumanResourcePayrollDeduction d WHERE d.payComponent = :payComponent AND d.deleted = false")
    List<HumanResourceEmployee> findDistinctEmployeesByPayComponent(HumanResourcePayrollPayComponent payComponent);
}
