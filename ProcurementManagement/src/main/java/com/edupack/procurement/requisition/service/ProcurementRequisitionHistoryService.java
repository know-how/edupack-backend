package com.edupack.procurement.requisition.service;

import com.edupack.commons.service.DomainService;
import com.edupack.procurement.requisition.Models.ProcurementRequisitionHistory;
import com.edupack.procurement.requisition.service.commads.CreateRequisitionHistory;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.requisition.service
 * @Date 17/11/2022
 */
@Service
public interface ProcurementRequisitionHistoryService extends DomainService<ProcurementRequisitionHistory, CreateRequisitionHistory, CreateRequisitionHistory> {
}