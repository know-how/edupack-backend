package com.edupack.comparative.service;

import com.edupack.commons.jpa.commands.CreateApprover;
import com.edupack.commons.service.DomainService;
import com.edupack.comparative.models.ProcurementComparativeApprover;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.comparative.service
 * @Date 16/11/2022
 */
@Service
public interface ComparativeApproverService extends DomainService<ProcurementComparativeApprover, CreateApprover,CreateApprover> {
    /* Created by knowhow on 16/11/2022 */
}
 