package com.edupack.requisition.service;

import com.edupack.commons.service.DomainService;
import com.edupack.common.commands.CreateStage;
import com.edupack.requisition.models.ProcurementRequisitionStage;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.requisition.service
 * @Date 16/11/2022
 */

@Service
public interface RequisitionStageService extends DomainService<ProcurementRequisitionStage, CreateStage, CreateStage> {
    /* Created by knowhow on 16/11/2022 */

    public Integer findMinimum();

    public ProcurementRequisitionStage findByPriority(int priority);

    public Integer findMax();
}
 