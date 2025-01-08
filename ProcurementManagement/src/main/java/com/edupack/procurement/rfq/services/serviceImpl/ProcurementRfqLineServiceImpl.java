package com.edupack.procurement.rfq.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.procurement.requisition.Repositories.ProcurementRequisitionRepository;
import com.edupack.procurement.requisition.service.ProcurementRequisitionService;
import com.edupack.procurement.rfq.Models.ProcurementRfqHeader;
import com.edupack.procurement.rfq.Models.ProcurementRfqLine;
import com.edupack.procurement.rfq.Repositories.ProcurementRfqHeaderRepository;
import com.edupack.procurement.rfq.Repositories.ProcurementRfqLineRepository;
//import com.edupack.procurement.rfq.services.ProcurementRfqHeaderService;
import com.edupack.procurement.rfq.services.ProcurementRfqLineService;
import com.edupack.procurement.rfq.services.commands.CreateRfqLine;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.rfq.services.serviceImpl
 * @Date 30/7/2023
 */
@Slf4j
@Service
public class ProcurementRfqLineServiceImpl extends DomainServiceImpl<ProcurementRfqLine, CreateRfqLine,CreateRfqLine> implements
        ProcurementRfqLineService {
    /* Created by knowhow on 30/7/2023 */

    private final ProcurementRfqLineRepository procurementRfqLineRepository;
//    private final ProcurementRfqHeaderService procurementRfqHeaderService;
    private final ProcurementRequisitionService procurementRequisitionService;
    private final ProcurementRfqHeaderRepository procurementRfqHeaderRepository;
    private final ProcurementRequisitionRepository procurementRequisitionRepository;

    public ProcurementRfqLineServiceImpl(ProcurementRfqLineRepository procurementRfqLineRepository, /*ProcurementRfqHeaderService procurementRfqHeaderService,*/ ProcurementRequisitionService procurementRequisitionService, ProcurementRfqHeaderRepository procurementRfqHeaderRepository, ProcurementRequisitionRepository procurementRequisitionRepository) {
        super(procurementRfqLineRepository);
        this.procurementRfqLineRepository = procurementRfqLineRepository;
//        this.procurementRfqHeaderService = procurementRfqHeaderService;
        this.procurementRequisitionService = procurementRequisitionService;
        this.procurementRfqHeaderRepository = procurementRfqHeaderRepository;
        this.procurementRequisitionRepository = procurementRequisitionRepository;
    }

    @Override
    public ProcurementRfqLine create(CreateRfqLine createRfqLine) {
//        val header = procurementRfqHeaderService.findById(createRfqLine.getHeader());
        val requisition = procurementRequisitionService.findById(createRfqLine.getRequisition());
        val rfqLine =  ProcurementRfqLine.fromCommand(createRfqLine);
//        rfqLine.setHeader(header);
        rfqLine.setRequisition(requisition);

        return procurementRfqLineRepository.save(rfqLine);
    }

    @Override
    public ProcurementRfqLine update(CreateRfqLine createRfqLine) {
        return null;
    }

    @Override
    protected Class<ProcurementRfqLine> getEntityClass() {
        return null;
    }

    @Override
    public boolean existsLine(long header, long requisition) {
        try{
            val headerLine = procurementRfqHeaderRepository.findById(header)
                    .orElseThrow(() -> new RecordNotFoundException("Header not found"));
            val requisionLine = procurementRequisitionRepository.findById(requisition)
                    .orElseThrow(() -> new RecordNotFoundException("Header not found"));
            return procurementRfqLineRepository.existsByHeaderAndRequisition(headerLine, requisionLine);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public Optional<ProcurementRfqLine> rfqLine(long id) {
        return procurementRfqLineRepository.findById(id);
    }
}
 