package com.edupack.common.repository;

import com.edupack.common.Entity.ProcurementBudgetBalance;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.common.repository
 * @Date 17/11/2022
 */
@Repository
public interface ProcurementBudgetBalanceRepository extends BaseDao<ProcurementBudgetBalance> {
    /* Created by knowhow on 17/11/2022 */

    ProcurementBudgetBalance findByDepartment(long department);

}
 