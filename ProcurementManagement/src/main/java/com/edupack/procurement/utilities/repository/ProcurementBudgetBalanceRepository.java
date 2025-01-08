package com.edupack.procurement.utilities.repository;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.procurement.utilities.Entity.ProcurementBudgetBalance;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.repository
 * @Date 17/11/2022
 */
@Repository
public interface ProcurementBudgetBalanceRepository extends BaseDao<ProcurementBudgetBalance> {
    /* Created by knowhow on 17/11/2022 */

    ProcurementBudgetBalance findByDepartment(HumanResourceDepartment department);

}
 