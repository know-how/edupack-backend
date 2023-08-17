package com.edupack.procurement.utilities.service;

import com.edupack.procurement.utilities.Entity.ProcurementBudgetAllocationLedger;
import com.edupack.procurement.utilities.commands.CreateAllocationLedger;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.service
 * @Date 17/11/2022
 */
@Service
public interface ProcurementBudgetAllocationLedgerService extends DomainService<ProcurementBudgetAllocationLedger, CreateAllocationLedger, CreateAllocationLedger> {
    /* Created by knowhow on 17/11/2022 */
}
 