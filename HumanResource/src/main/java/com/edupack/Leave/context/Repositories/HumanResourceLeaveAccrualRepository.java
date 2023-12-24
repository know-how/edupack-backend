package com.edupack.Leave.context.Repositories;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Leave.context.Models.HumanResourceLeaveAccrual;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Repositories
 * @Date 15/09/2023
 */
@Repository
public interface HumanResourceLeaveAccrualRepository extends BaseDao<HumanResourceLeaveAccrual> {
    boolean existsByEmployeeAndIdIsNot(HumanResourceEmployee employee, Long id);
    Optional<HumanResourceLeaveAccrual> findByEmployee(HumanResourceEmployee employee);
    Optional<HumanResourceLeaveAccrual> findByEmployeeId(Long employeeId);
}
