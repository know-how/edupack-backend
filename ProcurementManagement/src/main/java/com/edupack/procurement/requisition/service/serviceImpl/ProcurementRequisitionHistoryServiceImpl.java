package com.edupack.procurement.requisition.service.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.procurement.requisition.Models.ProcurementRequisitionHistory;
import com.edupack.procurement.requisition.Repositories.ProcurementRequisitionHistoryRepository;
import com.edupack.procurement.requisition.service.ProcurementRequisitionHistoryService;
import com.edupack.procurement.requisition.service.ProcurementRequisitionService;
import com.edupack.procurement.requisition.service.commads.CreateRequisitionHistory;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.requisition.service.serviceImpl
 * @Date 17/11/2022
 */
@Slf4j
@Service
public class ProcurementRequisitionHistoryServiceImpl extends DomainServiceImpl<ProcurementRequisitionHistory, CreateRequisitionHistory, CreateRequisitionHistory> implements ProcurementRequisitionHistoryService {
    /* Created by knowhow on 17/11/2022 */

    private final ProcurementRequisitionHistoryRepository procurementRequisitionHistoryRepository;
    private final ProcurementRequisitionService procurementRequisitionService;
    private final HumanResourceEmployeeService humanResourceEmployeeService;

    public ProcurementRequisitionHistoryServiceImpl(
        ProcurementRequisitionHistoryRepository procurementRequisitionHistoryRepository,
        ProcurementRequisitionService procurementRequisitionService,
        HumanResourceEmployeeService humanResourceEmployeeService
    ){
        super(procurementRequisitionHistoryRepository);
        this.procurementRequisitionHistoryRepository = procurementRequisitionHistoryRepository;
        this.procurementRequisitionService = procurementRequisitionService;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @Override
    public ProcurementRequisitionHistory create(CreateRequisitionHistory createRequisitionHistory) {
        try {
            validate(createRequisitionHistory);
            val requisition = procurementRequisitionService.findById(createRequisitionHistory.getRequisition());
            val approver = humanResourceEmployeeService.findById(createRequisitionHistory.getApprover());
            val history = ProcurementRequisitionHistory.fromCommand(createRequisitionHistory);
            history.setRequisition(requisition);
            history.setEmployee(approver);
            return procurementRequisitionHistoryRepository.save(history);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementRequisitionHistory update(CreateRequisitionHistory createRequisitionHistory) {
        return null;
    }

    @Override
    protected Class<ProcurementRequisitionHistory> getEntityClass() {
        return null;
    }
}