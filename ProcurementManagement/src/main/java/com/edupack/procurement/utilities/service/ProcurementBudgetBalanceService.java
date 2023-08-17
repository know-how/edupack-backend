package com.edupack.procurement.utilities.service;

import com.edupack.procurement.utilities.Entity.ProcurementBudgetBalance;
import com.edupack.procurement.utilities.commands.CreateBudgetBalance;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.service
 * @Date 17/11/2022
 */
@Service
public interface ProcurementBudgetBalanceService extends DomainService<ProcurementBudgetBalance, CreateBudgetBalance,CreateBudgetBalance> {

    public ProcurementBudgetBalance findByDepartment(long department);
}
