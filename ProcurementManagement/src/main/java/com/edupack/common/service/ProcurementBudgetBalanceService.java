package com.edupack.common.service;

import com.edupack.common.Entity.ProcurementBudgetBalance;
import com.edupack.common.commands.CreateBudgetBalance;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.common.service
 * @Date 17/11/2022
 */
@Service
public interface ProcurementBudgetBalanceService extends DomainService<ProcurementBudgetBalance, CreateBudgetBalance,CreateBudgetBalance> {

    public ProcurementBudgetBalance findByDepartment(long department);
}
