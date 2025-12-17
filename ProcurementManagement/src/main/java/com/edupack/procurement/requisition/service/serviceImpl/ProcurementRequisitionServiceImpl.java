package com.edupack.procurement.requisition.service.serviceImpl;

import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.procurement.requisition.Models.ProcurementRequisitionHistory;
import com.edupack.procurement.requisition.Repositories.ProcurementRequisitionHistoryRepository;
import com.edupack.procurement.requisition.service.ProcurementRequisitionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.edupack.procurement.utilities.service.ProcurementBudgetBalanceService;
import com.edupack.procurement.utilities.service.ProcurementCategoryService;
import com.edupack.procurement.utilities.service.ProcurementUnitService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.Hr.context.services.HumanResourceDepartmentService;
import com.edupack.parameters.currency.context.CurrencyService;
import com.edupack.procurement.requisition.Models.ProcurementRequisition;
import com.edupack.procurement.requisition.Repositories.ProcurementRequisitionRepository;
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
@Service
@Transactional
public class ProcurementRequisitionServiceImpl
        extends DomainServiceImpl<ProcurementRequisition, CreateRequisition, CreateRequisition>
        implements ProcurementRequisitionService {
    /* Created by knowhow on 17/11/2022 */

    private final ProcurementRequisitionRepository procurementRequisitionRepository;
    private final RequisitionStageService requisitionStageService;
    private final ProcurementRequisitionHistoryRepository procurementRequisitionHistoryRepository;
    private final ProcurementCategoryService requisitionCategoryService;
    private final ProcurementUnitService procurementUnitService;
    private final CurrencyService currencyService;
    private final ProcurementBudgetBalanceService procurementBudgetBalanceService;
    private final HumanResourceDepartmentService humanResourceDepartmentService;
    private final HumanResourceEmployeeService humanResourceEmployeeService;

    public ProcurementRequisitionServiceImpl(ProcurementRequisitionRepository procurementRequisitionRepository,
            RequisitionStageService requisitionStageService,
            ProcurementRequisitionHistoryRepository procurementRequisitionHistoryRepository,
            ProcurementCategoryService requisitionCategoryService,
            ProcurementUnitService procurementUnitService,
            CurrencyService currencyService,
            ProcurementBudgetBalanceService procurementBudgetBalanceService,
            HumanResourceDepartmentService humanResourceDepartmentService,
            HumanResourceEmployeeService humanResourceEmployeeService) {
        super(procurementRequisitionRepository);
        this.procurementRequisitionRepository = procurementRequisitionRepository;
        this.requisitionStageService = requisitionStageService;
        this.procurementRequisitionHistoryRepository = procurementRequisitionHistoryRepository;
        this.requisitionCategoryService = requisitionCategoryService;
        this.procurementUnitService = procurementUnitService;
        this.currencyService = currencyService;
        this.procurementBudgetBalanceService = procurementBudgetBalanceService;
        this.humanResourceDepartmentService = humanResourceDepartmentService;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @Override
    public ProcurementRequisition create(CreateRequisition createRequisition) {
        try {
            validate(createRequisition);
            val unit = procurementUnitService.findById(createRequisition.getUnit());
            val category = requisitionCategoryService.findById(createRequisition.getCategory());
            val exist = procurementRequisitionRepository.existsByNameAndCategoryAndUnit(createRequisition.getName(),
                    category, unit);
            val department = humanResourceDepartmentService.findById(createRequisition.getDepartment());
            val budget_balance = procurementBudgetBalanceService.findByDepartment(createRequisition.getDepartment());
            val approver = humanResourceEmployeeService.findById(createRequisition.getEmployee());
            if (exist) {
                throw new InvalidRequestException("Request already sent");
            }
            int compare = (budget_balance.getBalance()).compareTo(BigDecimal.valueOf(createRequisition.getQuantity())
                    .multiply(BigDecimal.valueOf(createRequisition.getUnit_cost())));

            if (compare < 0) {
                throw new InvalidRequestException("Exceeds allocated balance");
            } else {
                val stage_min = requisitionStageService.findMinimum();
                val stage = requisitionStageService.findByPriority(stage_min);
                val historyCommand = new CreateRequisitionHistory();
                val currency = currencyService.findById(createRequisition.getCategory());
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

                val history = ProcurementRequisitionHistory.fromCommand(historyCommand);
                history.setRequisition(requisition);
                history.setEmployee(approver);
                procurementRequisitionHistoryRepository.save(history);
                return procurementRequisitionRepository.save(requisition);
            }
        } catch (Exception ex) {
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
            val exist = procurementRequisitionRepository.existsByNameAndCategoryAndUnit(createRequisition.getName(),
                    category, unit);
            val budget_balance = procurementBudgetBalanceService.findByDepartment(createRequisition.getDepartment());
            val approver = humanResourceEmployeeService.findById(createRequisition.getEmployee());
            if (exist) {
                throw new InvalidRequestException("Request already sent");
            }
            int compare = (budget_balance.getBalance()).compareTo(BigDecimal.valueOf(createRequisition.getQuantity())
                    .multiply(BigDecimal.valueOf(createRequisition.getUnit_cost())));

            if (compare < 0) {
                throw new InvalidRequestException("Exceeds allocated balance");
            } else {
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

                val history = ProcurementRequisitionHistory.fromCommand(historyCommand);
                history.setRequisition(requisition);
                history.setEmployee(approver);
                procurementRequisitionHistoryRepository.save(history);

                return procurementRequisitionRepository.save(requisition);
            }
        } catch (Exception ex) {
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

    @Override
    public ProcurementRequisition approve(Long id) {
        try {
            val requisition = procurementRequisitionRepository.findById(id)
                    .orElseThrow(() -> new InvalidRequestException("Requisition not found"));

            // Get current stage and move to next
            val currentStage = requisition.getStage();
            val nextPriority = currentStage.getPriority() + 1;
            val nextStage = requisitionStageService.findByPriority(nextPriority);

            if (nextStage != null) {
                requisition.setStage(nextStage);
            } else {
                // If no next stage, considered fully approved? Or status change needed?
                // For now, let's assume we just keep it at last stage or logic implies
                // completed.
                // Or maybe set status to APPROVED if enum exists.
            }

            return procurementRequisitionRepository.save(requisition);
        } catch (Exception ex) {
            throw new InvalidRequestException("Error approving requisition: " + ex.getMessage());
        }
    }

    @Override
    public ProcurementRequisition reject(Long id, String reason) {
        try {
            val requisition = procurementRequisitionRepository.findById(id)
                    .orElseThrow(() -> new InvalidRequestException("Requisition not found"));

            // Logic to reject, maybe set status to REJECTED if field exists, or move to
            // earlier stage
            // The model has a 'status' field of type RequestStatus (enum).
            requisition.setStatus(com.edupack.procurement.utilities.Enum.RequestStatus.REJECTED);

            // Also log history
            val historyCommand = new CreateRequisitionHistory();
            historyCommand.setRequisition(requisition.getId());
            // historyCommand.setApprover(); // Need current user, but for now skipping
            // context unaware parts
            historyCommand.setComment("Rejected: " + reason);
            historyCommand.setOutcome("Rejected");

            val history = ProcurementRequisitionHistory.fromCommand(historyCommand);
            history.setRequisition(requisition);
            procurementRequisitionHistoryRepository.save(history);

            return procurementRequisitionRepository.save(requisition);
        } catch (Exception ex) {
            throw new InvalidRequestException("Error rejecting requisition: " + ex.getMessage());
        }
    }

    @Override
    public org.springframework.data.domain.Page<ProcurementRequisition> findByStatus(String status,
            org.springframework.data.domain.Pageable pageable) {
        try {
            com.edupack.procurement.utilities.Enum.RequestStatus requestStatus = com.edupack.procurement.utilities.Enum.RequestStatus
                    .valueOf(status.toUpperCase());
            return procurementRequisitionRepository.findByStatus(requestStatus, pageable);
        } catch (IllegalArgumentException e) {
            throw new InvalidRequestException("Invalid status: " + status);
        }
    }

    @Override
    public org.springframework.data.domain.Page<ProcurementRequisition> findByDepartment(Long departmentId,
            org.springframework.data.domain.Pageable pageable) {
        val department = humanResourceDepartmentService.findById(departmentId);
        return procurementRequisitionRepository.findByDepartment(department, pageable);
    }
}
