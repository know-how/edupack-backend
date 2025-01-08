package com.edupack.procurement.comparative.service.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.procurement.comparative.Models.ProcurementComparativeSchedule;
import com.edupack.procurement.comparative.Repositories.ProcurementComparativeScheduleRepository;
import com.edupack.procurement.comparative.service.ProcurementComparativeScheduleService;
import com.edupack.procurement.comparative.service.ProcurementComparativeStageService;
import com.edupack.procurement.comparative.service.commads.CreateComparativeSchedule;
import com.edupack.procurement.requisition.service.ProcurementRequisitionHistoryService;
import com.edupack.procurement.requisition.service.commads.CreateRequisitionHistory;
import com.edupack.procurement.rfq.services.ProcurementRfqHeaderService;
import com.edupack.supplier.Services.SupplierQuotationService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.service.serviceImpl
 * @Date 15/8/2023
 */
@Slf4j
@Service
@Transactional
public class ProcurementComparativeScheduleServiceImpl extends DomainServiceImpl<ProcurementComparativeSchedule,CreateComparativeSchedule, CreateComparativeSchedule> implements
        ProcurementComparativeScheduleService {
    /* Created by knowhow on 15/8/2023 */

    private final ProcurementComparativeScheduleRepository procurementComparativeScheduleRepository;
    private final ProcurementRfqHeaderService procurementRfqHeaderService;
    private final ProcurementComparativeStageService procurementComparativeStageService;
    private final SupplierQuotationService supplierQuotationService;
    private final ProcurementRequisitionHistoryService requisitionHistoryService;

    public ProcurementComparativeScheduleServiceImpl(ProcurementComparativeScheduleRepository procurementComparativeScheduleRepository, ProcurementRfqHeaderService procurementRfqHeaderService, ProcurementComparativeStageService procurementComparativeStageService, SupplierQuotationService supplierQuotationService, ProcurementRequisitionHistoryService requisitionHistoryService) {
        super(procurementComparativeScheduleRepository);
        this.procurementComparativeScheduleRepository = procurementComparativeScheduleRepository;
        this.procurementRfqHeaderService = procurementRfqHeaderService;
        this.procurementComparativeStageService = procurementComparativeStageService;
        this.supplierQuotationService = supplierQuotationService;
        this.requisitionHistoryService = requisitionHistoryService;
    }

    @Override
    public ProcurementComparativeSchedule create(CreateComparativeSchedule createComparativeSchedule) {
        try{
            val header = procurementRfqHeaderService.findById(createComparativeSchedule.getHeader());
            val stage_min = procurementComparativeStageService.findMinimum();
            val stage = procurementComparativeStageService.findByPriority(stage_min);
            val historyCommand = new CreateRequisitionHistory();
            val suppliersQuotations = supplierQuotationService.getQuotationsByIds(createComparativeSchedule.getSupplierQuotation());
            if (procurementComparativeScheduleRepository.existsByHeader(header)){
                throw new InvalidRequestException("Record already exists");
            }
            val comparative = ProcurementComparativeSchedule.fromCommand(createComparativeSchedule);
            comparative.setStage(stage);
            comparative.setSupplierQuotation(suppliersQuotations);
            comparative.setHeader(header);

//            historyCommand.setRequisition(requisition.getId());
//            historyCommand.setApprover(createRequisition.getEmployee());
//            historyCommand.setComment("Comparative Schedule");
//            historyCommand.setOutcome("Comparative SChedule");
            return procurementComparativeScheduleRepository.save(comparative);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementComparativeSchedule update(CreateComparativeSchedule createComparativeSchedule) {
        return null;
    }

    @Override
    protected Class<ProcurementComparativeSchedule> getEntityClass() {
        return null;
    }
}
 