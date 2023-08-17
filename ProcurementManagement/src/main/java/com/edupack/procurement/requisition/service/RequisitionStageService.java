package com.edupack.procurement.requisition.service;

import com.edupack.commons.service.DomainService;
import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.procurement.requisition.Models.ProcurementRequisitionStage;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.requisition.service
 * @Date 16/11/2022
 */

@Service
public interface RequisitionStageService extends DomainService<ProcurementRequisitionStage, CreateStage, CreateStage> {
    /* Created by knowhow on 16/11/2022 */

    public Integer findMinimum();

    public ProcurementRequisitionStage findByPriority(int priority);

    public Integer findMax();
}
 