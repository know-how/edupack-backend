package com.edupack.requisition.service;

import com.edupack.commons.jpa.commands.CreateApprover;
import com.edupack.commons.service.DomainService;
import com.edupack.requisition.models.ProcurementRequisitionApprover;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.comparative.service
 * @Date 16/11/2022
 */
@Service
public interface RequisitionApproverService extends DomainService<ProcurementRequisitionApprover, CreateApprover,CreateApprover> {
    /* Created by knowhow on 16/11/2022 */
}
 