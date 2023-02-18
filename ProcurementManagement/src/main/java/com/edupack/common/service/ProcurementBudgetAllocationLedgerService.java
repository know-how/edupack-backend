package com.edupack.common.service;

import com.edupack.common.Entity.ProcurementBudgetAllocationLedger;
import com.edupack.common.commands.CreateAllocationLedger;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.common.service
 * @Date 17/11/2022
 */
@Service
public interface ProcurementBudgetAllocationLedgerService extends DomainService<ProcurementBudgetAllocationLedger, CreateAllocationLedger, CreateAllocationLedger> {
    /* Created by knowhow on 17/11/2022 */
}
 