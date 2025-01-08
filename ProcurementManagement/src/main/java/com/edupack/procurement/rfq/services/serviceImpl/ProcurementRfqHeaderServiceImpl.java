package com.edupack.procurement.rfq.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.parameters.currency.context.CurrencyService;
import com.edupack.procurement.requisition.service.ProcurementRequisitionHistoryService;
import com.edupack.procurement.requisition.service.ProcurementRequisitionService;
import com.edupack.procurement.requisition.service.commads.CreateRequisitionHistory;
import com.edupack.procurement.rfq.Models.ProcurementRfqHeader;
import com.edupack.procurement.rfq.Repositories.ProcurementRfqHeaderRepository;
import com.edupack.procurement.rfq.services.ProcurementRfqHeaderService;
import com.edupack.procurement.rfq.services.ProcurementRfqLineService;
import com.edupack.procurement.rfq.services.commands.CreateRfqHeader;
import com.edupack.procurement.rfq.services.commands.CreateRfqLine;
import com.edupack.procurement.utilities.service.ProcurementCategoryService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.rfq.services.serviceImpl
 * @Date 30/7/2023
 */
@Service
@Transactional
@Slf4j
public class ProcurementRfqHeaderServiceImpl extends DomainServiceImpl<ProcurementRfqHeader, CreateRfqHeader,CreateRfqHeader> implements
        ProcurementRfqHeaderService {
    /* Created by knowhow on 30/7/2023 */

    private final ProcurementRfqHeaderRepository procurementRfqHeaderRepository;
    private final ProcurementRfqLineService procurementRfqLineService;
    private final HumanResourceEmployeeService humanResourceEmployeeService;
    private final ProcurementCategoryService procurementCategoryService;
    private final CurrencyService currencyService;
    private final ProcurementRequisitionService procurementRequisitionService;
    private final ProcurementRequisitionHistoryService procurementRequisitionHistoryService;

    public ProcurementRfqHeaderServiceImpl(ProcurementRfqHeaderRepository procurementRfqHeaderRepository, ProcurementRfqLineService procurementRfqLineService, HumanResourceEmployeeService humanResourceEmployeeService, ProcurementCategoryService procurementCategoryService, CurrencyService currencyService, ProcurementRequisitionService procurementRequisitionService, ProcurementRequisitionHistoryService procurementRequisitionHistoryService) {
        super(procurementRfqHeaderRepository);
        this.procurementRfqHeaderRepository = procurementRfqHeaderRepository;
        this.procurementRfqLineService = procurementRfqLineService;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
        this.procurementCategoryService = procurementCategoryService;
        this.currencyService = currencyService;
        this.procurementRequisitionService = procurementRequisitionService;
        this.procurementRequisitionHistoryService = procurementRequisitionHistoryService;
    }

    @Override
    public ProcurementRfqHeader create(CreateRfqHeader createRfqHeader) {
        try{
            int comparison = createRfqHeader.getClosing_date().compareTo(createRfqHeader.getOpening_date());
            if(comparison < 0){
                throw new InvalidRequestException("End date can not be greater than opening date");
            }
            val employee = humanResourceEmployeeService.findById(createRfqHeader.getCreated_by());
            val category = procurementCategoryService.findById(createRfqHeader.getCategory());
            val currency = currencyService.findById(createRfqHeader.getCurrency());
            val historyCommand = new CreateRequisitionHistory();
            val createRfqLine = new CreateRfqLine();
            if(createRfqHeader.getRequisitions().isEmpty()){
                throw new InvalidRequestException("No requisition items selected ");
            }else {
                val rfqHeader = ProcurementRfqHeader.fromCommand(createRfqHeader);
                rfqHeader.setCategory(category);
                rfqHeader.setCurrency(currency);
                rfqHeader.setCreated_by(employee);

                createRfqHeader.getRequisitions().forEach(item->{
                    val requisition = procurementRequisitionService.findById(item);
                    createRfqLine.setHeader(rfqHeader.getId());
                    createRfqLine.setRequisition(item);
                    if(procurementRfqLineService.existsLine(rfqHeader.getId(),item)){
                        throw new InvalidRequestException("Requisition line already exists");
                    }

                    if(requisition.getTotal_cost() > category.getThreshold()){
                        throw new InvalidRequestException("Requisition line is above threshold limit");
                    }

                    historyCommand.setRequisition(item);
                    historyCommand.setApprover(createRfqHeader.getCreated_by());
                    historyCommand.setComment("Approved for request for quotations");
                    historyCommand.setOutcome("Rfq Initiated");

                    procurementRfqLineService.create(createRfqLine);
                    procurementRequisitionHistoryService.create(historyCommand);
                });
                return procurementRfqHeaderRepository.save(rfqHeader);
            }
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public ProcurementRfqHeader update(CreateRfqHeader createRfqHeader) {
        return null;
    }

    @Override
    protected Class<ProcurementRfqHeader> getEntityClass() {
        return null;
    }
}
 