package com.edupack.procurement.requisition.service.serviceImpl;

import com.edupack.procurement.requisition.service.ProcurementRequisitionService;
import org.springframework.transaction.annotation.Transactional;

import com.edupack.procurement.utilities.service.ProcurementBudgetBalanceService;
import com.edupack.procurement.utilities.service.ProcurementCategoryService;
import com.edupack.procurement.utilities.service.ProcurementUnitService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hr.context.services.HumanResourceDepartmentService;
import com.edupack.parameters.currency.context.CurrencyService;
import com.edupack.procurement.requisition.Models.ProcurementRequisition;
import com.edupack.procurement.requisition.Repositories.ProcurementRequisitionRepository;
import com.edupack.procurement.requisition.service.ProcurementRequisitionHistoryService;
import com.edupack.procurement.requisition.service.RequisitionStageService;
import com.edupack.procurement.requisition.service.commads.CreateRequisition;
import com.edupack.procurement.requisition.service.commads.CreateRequisitionHistory;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import java.math.BigDecimal;
import java.util.Optional;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.requisition.service.serviceImpl
 * @Date 17/11/2022
 */
@Slf4j
@Transactional
public class ProcurementRequisitionServiceImpl extends DomainServiceImpl<ProcurementRequisition, CreateRequisition, CreateRequisition>
implements ProcurementRequisitionService {
    /* Created by knowhow on 17/11/2022 */

    private final ProcurementRequisitionRepository procurementRequisitionRepository;
    private final RequisitionStageService requisitionStageService;
    private final ProcurementRequisitionHistoryService requisitionHistoryService;
    private final ProcurementCategoryService requisitionCategoryService;
    private final ProcurementUnitService procurementUnitService;
    private final CurrencyService currencyService;
    private final ProcurementBudgetBalanceService procurementBudgetBalanceService;
    private final HumanResourceDepartmentService humanResourceDepartmentService;

    public ProcurementRequisitionServiceImpl(ProcurementRequisitionRepository procurementRequisitionRepository,
                                             RequisitionStageService requisitionStageService,
                                             ProcurementCategoryService requisitionCategoryService,
                                             ProcurementUnitService procurementUnitService,
                                             CurrencyService currencyService,
                                             ProcurementBudgetBalanceService procurementBudgetBalanceService,
                                             ProcurementRequisitionHistoryService requisitionHistoryService,
                                             HumanResourceDepartmentService humanResourceDepartmentService) {
        super(procurementRequisitionRepository);
        this.procurementRequisitionRepository = procurementRequisitionRepository;
        this.requisitionStageService = requisitionStageService;
        this.requisitionCategoryService = requisitionCategoryService;
        this.procurementUnitService = procurementUnitService;
        this.currencyService = currencyService;
        this.procurementBudgetBalanceService = procurementBudgetBalanceService;
        this.requisitionHistoryService = requisitionHistoryService;
        this.humanResourceDepartmentService=humanResourceDepartmentService;
    }

    @Override
    public ProcurementRequisition create(CreateRequisition createRequisition) {
        try {
            validate(createRequisition);
            val unit = procurementUnitService.findById(createRequisition.getUnit());
            val category = requisitionCategoryService.findById(createRequisition.getCategory());
            val exist = procurementRequisitionRepository.existsByNameAndCategoryAndUnit(createRequisition.getName(), category, unit);
            val department = humanResourceDepartmentService.findById(createRequisition.getDepartment());
            val budget_balance = procurementBudgetBalanceService.findByDepartment(createRequisition.getDepartment());
            if (exist) {
                throw new InvalidRequestException("Request already sent");
            }
            int compare = (budget_balance.getBalance()).compareTo(BigDecimal.valueOf(createRequisition.getQuantity()).multiply(BigDecimal.valueOf(createRequisition.getUnit_cost())));

            if(compare < 0){
                   throw new InvalidRequestException("Exceeds allocated balance");
            }else{
                val stage_min =requisitionStageService.findMinimum();
                val stage =requisitionStageService.findByPriority(stage_min);
                val historyCommand = new CreateRequisitionHistory();
                val currency =currencyService.findById(createRequisition.getCategory());
                val requisition = ProcurementRequisition.fromCommand(createRequisition);
                requisition.setStage(stage);
                requisition.setUnit(unit);
                requisition.setCategory(category);
                requisition.setDepartment(department);
                requisition.setCurrency(currency);

                historyCommand.setRequisition(requisition.getId());
                historyCommand.setApprover(createRequisition.getEmployee());
                historyCommand.setComment("Requisition Initiated");
                historyCommand.setOutcome("Initiated");

                requisitionHistoryService.create(historyCommand);
                return procurementRequisitionRepository.save(requisition);
            }
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementRequisition update(CreateRequisition createRequisition) {
        try {
            validate(createRequisition);
            val unit = procurementUnitService.findById(createRequisition.getUnit());
            val category = requisitionCategoryService.findById(createRequisition.getCategory());
            val exist = procurementRequisitionRepository.existsByNameAndCategoryAndUnit(createRequisition.getName(), category, unit);
            val budget_balance = procurementBudgetBalanceService.findByDepartment(createRequisition.getDepartment());
            if (exist) {
                throw new InvalidRequestException("Request already sent");
            }
            int compare = (budget_balance.getBalance()).compareTo(BigDecimal.valueOf(createRequisition.getQuantity()).multiply(BigDecimal.valueOf(createRequisition.getUnit_cost())));

            if(compare < 0){
                throw new InvalidRequestException("Exceeds allocated balance");
            }else {
                val stage_min = requisitionStageService.findMinimum();
                val stage = requisitionStageService.findByPriority(stage_min);
                val historyCommand = new CreateRequisitionHistory();
                val currency = currencyService.findById(createRequisition.getCategory());
                val requisition = ProcurementRequisition.fromCommand(createRequisition);
                requisition.setStage(stage);
                requisition.setUnit(unit);
                requisition.setCategory(category);
                requisition.setCurrency(currency);

                historyCommand.setRequisition(requisition.getId());
                historyCommand.setApprover(createRequisition.getEmployee());
                historyCommand.setComment("Requisition Updated");
                historyCommand.setOutcome("Intitiated");

                requisitionHistoryService.create(historyCommand);

                return procurementRequisitionRepository.save(requisition);
            }
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    protected Class<ProcurementRequisition> getEntityClass() {
        return null;
    }

    @Override
    public Optional<ProcurementRequisition> requisition(long id) {
        return procurementRequisitionRepository.findById(id);
    }
}
 