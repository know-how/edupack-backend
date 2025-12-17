package com.edupack.procurement.requisition.service;

import com.edupack.commons.service.DomainService;
import com.edupack.procurement.requisition.Models.ProcurementRequisition;
import com.edupack.procurement.requisition.service.commads.CreateRequisition;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.requisition.service
 * @Date 17/11/2022
 */
@Service
public interface ProcurementRequisitionService
        extends DomainService<ProcurementRequisition, CreateRequisition, CreateRequisition> {
    Optional<ProcurementRequisition> requisition(long id);

    ProcurementRequisition approve(Long id);

    ProcurementRequisition reject(Long id, String reason);

    org.springframework.data.domain.Page<ProcurementRequisition> findByStatus(String status,
            org.springframework.data.domain.Pageable pageable);

    org.springframework.data.domain.Page<ProcurementRequisition> findByDepartment(Long departmentId,
            org.springframework.data.domain.Pageable pageable);
}
