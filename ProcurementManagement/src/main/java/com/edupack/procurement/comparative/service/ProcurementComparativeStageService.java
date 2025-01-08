package com.edupack.procurement.comparative.service;

import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.commons.service.DomainService;
import com.edupack.procurement.comparative.Models.ProcurementComparativeStage;
import com.edupack.procurement.requisition.Models.ProcurementRequisitionStage;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.service
 * @Date 16/11/2022
 */

public interface ProcurementComparativeStageService extends DomainService<ProcurementComparativeStage, CreateStage, CreateStage> {
    /* Created by knowhow on 16/11/2022 */
    public Integer findMinimum();

    public ProcurementComparativeStage findByPriority(Integer priority);

    public Integer findMax();

}
 