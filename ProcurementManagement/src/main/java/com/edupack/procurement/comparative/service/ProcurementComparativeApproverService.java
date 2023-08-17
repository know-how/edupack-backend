package com.edupack.procurement.comparative.service;

import com.edupack.commons.jpa.commands.CreateApprover;
import com.edupack.commons.service.DomainService;
import com.edupack.procurement.comparative.models.ProcurementComparativeApprover;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.service
 * @Date 16/11/2022
 */
@Service
public interface ProcurementComparativeApproverService extends DomainService<ProcurementComparativeApprover, CreateApprover,CreateApprover> {
    /* Created by knowhow on 16/11/2022 */
}
 