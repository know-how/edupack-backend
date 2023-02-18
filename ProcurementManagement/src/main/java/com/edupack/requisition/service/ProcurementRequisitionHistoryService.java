package com.edupack.requisition.service;

import com.edupack.commons.service.DomainService;
import com.edupack.requisition.models.ProcurementRequisitionHistory;
import com.edupack.requisition.service.commads.CreateRequisitionHistory;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.requisition.service
 * @Date 17/11/2022
 */
@Service
public interface ProcurementRequisitionHistoryService extends DomainService<ProcurementRequisitionHistory, CreateRequisitionHistory, CreateRequisitionHistory> {
}