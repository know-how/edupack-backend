package com.edupack.procurement.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.commons.enums.ApprovalStatus;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.FinanceBudget;
import com.edupack.financialcore.Model.VoteLine;
import com.edupack.financialcore.Repositories.FinanceBudgetRepository;
import com.edupack.financialcore.services.VoteLineService;
import com.edupack.parameters.uom.context.UnitOfMeasurement;
import com.edupack.parameters.uom.context.UnitOfMeasurementDao;
import com.edupack.procurement.Model.ProcurementItemUnit;
import com.edupack.procurement.Model.ProcurementRequisitionHeader;
import com.edupack.procurement.Model.ProcurementRequisitionHistory;
import com.edupack.procurement.Model.ProcurementRequisitionLine;
import com.edupack.procurement.Model.ProcurementRequisitionStage;
import com.edupack.procurement.Model.ProcurementRequisitionStageApprover;
import com.edupack.procurement.Repositories.ProcurementItemUnitRepository;
import com.edupack.procurement.Repositories.ProcurementRequisitionHeaderRepository;
import com.edupack.procurement.Repositories.ProcurementRequisitionHistoryRepository;
import com.edupack.procurement.Repositories.ProcurementRequisitionLineRepository;
import com.edupack.procurement.Repositories.ProcurementRequisitionStageApproverRepository;
import com.edupack.procurement.Repositories.ProcurementRequisitionStageRepository;
import com.edupack.procurement.services.RequisitionService;
import com.edupack.procurement.services.commands.AddRequisitionStageApproverCommand;
import com.edupack.procurement.services.commands.CreateRequisitionCommand;
import com.edupack.procurement.services.commands.CreateRequisitionLineCommand;
import com.edupack.procurement.services.commands.CreateRequisitionStageCommand;
import com.edupack.procurement.services.commands.DecisionCommand;
import com.edupack.procurement.services.commands.RequisitionDecisionCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RequisitionServiceImpl implements RequisitionService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APPROVED = "APPROVED";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final String STATUS_ALLOCATED = "ALLOCATED";
    private static final String SOURCE_REQUISITION = "REQUISITION_LINE";
    private static final String LEDGER_PENDING = "PENDING";

    private final ProcurementRequisitionHeaderRepository headerRepository;
    private final ProcurementRequisitionLineRepository lineRepository;
    private final ProcurementRequisitionHistoryRepository historyRepository;
    private final ProcurementItemUnitRepository itemUnitRepository;
    private final ProcurementRequisitionStageRepository stageRepository;
    private final ProcurementRequisitionStageApproverRepository stageApproverRepository;
    private final UnitOfMeasurementDao unitOfMeasurementDao;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final FinanceBudgetRepository financeBudgetRepository;
    private final VoteLineService voteLineService;

    @Override
    public ProcurementRequisitionHeader create(CreateRequisitionCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Requisition payload is required");
        }
        if (command.requisitionDate() == null) {
            throw new InvalidRequestException("Requisition date is required");
        }
        List<CreateRequisitionLineCommand> lineCommands = command.lines();
        if (lineCommands == null || lineCommands.isEmpty()) {
            throw new InvalidRequestException("A requisition must contain at least one line");
        }

        ProcurementRequisitionStage firstStage = stageRepository
                .findFirstByDeletedFalseOrderByPriorityAscIdAsc()
                .orElse(null);

        ProcurementRequisitionHeader header = new ProcurementRequisitionHeader();
        header.setRequisitionDate(command.requisitionDate());
        header.setDepartmentId(command.departmentId());
        header.setRequester(trimToNull(command.requester()));
        header.setNotes(trimToNull(command.notes()));
        header.setBudgetId(command.budgetId());
        header.setStage(firstStage);
        header.setStatus(firstStage != null ? STATUS_PENDING : STATUS_APPROVED);
        header = headerRepository.save(header);
        recordHistory(header, null, firstStage, actor(), "Requisition created", ApprovalStatus.PENDING);

        BigDecimal requisitionTotal = BigDecimal.ZERO;
        List<ProcurementRequisitionLine> savedLines = new ArrayList<>();
        for (CreateRequisitionLineCommand lineCommand : lineCommands) {
            ProcurementRequisitionLine line = buildLine(header, lineCommand);
            line = lineRepository.save(line);
            savedLines.add(line);
            requisitionTotal = requisitionTotal.add(nonNull(line.getTotalCost()));
        }

        debitBudgetAndVoteLines(header, savedLines, requisitionTotal);
        return header;
    }

    @Override
    @Transactional(readOnly = true)
    public ProcurementRequisitionHeader findById(Long id) {
        return requireHeader(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProcurementRequisitionHeader> findAll(Pageable pageable) {
        return headerRepository.findByDeletedFalse(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementRequisitionLine> findLines(Long headerId) {
        requireHeader(headerId);
        return lineRepository.findByHeaderIdOrderByIdAsc(headerId);
    }

    @Override
    public ProcurementRequisitionHeader approve(Long requisitionId, RequisitionDecisionCommand command) {
        ProcurementRequisitionHeader header = requireHeader(requisitionId);
        if (!STATUS_PENDING.equalsIgnoreCase(header.getStatus())) {
            throw new InvalidRequestException("Only requisitions pending approval can be approved");
        }
        String approver = approverName(command);
        String comment = command == null ? null : trimToNull(command.comment());
        ProcurementRequisitionStage current = header.getStage();

        ProcurementRequisitionStage next = stageRepository.findByDeletedFalseOrderByPriorityAscIdAsc().stream()
                .filter(stage -> current == null || priority(stage) > priority(current))
                .findFirst()
                .orElse(null);

        recordHistory(header, null, current, approver, comment, ApprovalStatus.APPROVED);

        if (next != null) {
            header.setStage(next);
            header.setStatus(STATUS_PENDING);
        } else {
            header.setStatus(STATUS_APPROVED);
        }
        return headerRepository.save(header);
    }

    @Override
    public ProcurementRequisitionHeader reject(Long requisitionId, RequisitionDecisionCommand command) {
        ProcurementRequisitionHeader header = requireHeader(requisitionId);
        if (!STATUS_PENDING.equalsIgnoreCase(header.getStatus())) {
            throw new InvalidRequestException("Only requisitions pending approval can be rejected");
        }
        String approver = approverName(command);
        String comment = command == null ? null : trimToNull(command.comment());
        recordHistory(header, null, header.getStage(), approver, comment, ApprovalStatus.REJECTED);

        header.setStatus(STATUS_REJECTED);
        header = headerRepository.save(header);

        for (ProcurementRequisitionLine line : lineRepository
                .findByHeaderIdAndStatus(header.getId(), STATUS_PENDING)) {
            line.setStatus(STATUS_REJECTED);
            lineRepository.save(line);
            releaseBudgetAndVoteCommitment(line, approver);
        }
        return header;
    }

    @Override
    public ProcurementRequisitionLine approveLine(Long lineId, DecisionCommand command) {
        ProcurementRequisitionLine line = requireLine(lineId);
        if (!STATUS_PENDING.equalsIgnoreCase(line.getStatus())) {
            throw new InvalidRequestException("Only PENDING requisition lines can be approved");
        }
        requireStageApprovalComplete(line);

        line.setStatus(STATUS_APPROVED);
        line = lineRepository.save(line);
        recordHistory(line.getHeader(), line, null, actor(command), comments(command),
                ApprovalStatus.APPROVED);

        long pendingLines = lineRepository.countByHeaderIdAndStatus(line.getHeader().getId(), STATUS_PENDING);
        if (pendingLines == 0) {
            ProcurementRequisitionHeader header = line.getHeader();
            header.setStatus(STATUS_ALLOCATED);
            headerRepository.save(header);
            for (ProcurementRequisitionLine headerLine : lineRepository
                    .findByHeaderIdOrderByIdAsc(header.getId())) {
                voteLineService.markPosted(SOURCE_REQUISITION, String.valueOf(headerLine.getId()));
            }
        }
        return line;
    }

    @Override
    public ProcurementRequisitionLine rejectLine(Long lineId, DecisionCommand command) {
        ProcurementRequisitionLine line = requireLine(lineId);
        if (!STATUS_PENDING.equalsIgnoreCase(line.getStatus())) {
            throw new InvalidRequestException("Only PENDING requisition lines can be rejected");
        }
        requireStageApprovalComplete(line);

        line.setStatus(STATUS_REJECTED);
        line = lineRepository.save(line);
        recordHistory(line.getHeader(), line, null, actor(command), comments(command),
                ApprovalStatus.REJECTED);

        releaseBudgetAndVoteCommitment(line, actor(command));
        return line;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementRequisitionHistory> findHistory(Long lineId) {
        requireLine(lineId);
        return historyRepository.findByLineIdOrderByIdAsc(lineId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementRequisitionHistory> history(Long requisitionId) {
        requireHeader(requisitionId);
        return historyRepository.findByRequisitionIdOrderByIdAsc(requisitionId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementRequisitionStage> listStages() {
        return stageRepository.findByDeletedFalseOrderByPriorityAscIdAsc();
    }

    @Override
    public ProcurementRequisitionStage createStage(CreateRequisitionStageCommand command) {
        if (command == null || !StringUtils.hasText(command.name())) {
            throw new InvalidRequestException("Stage name is required");
        }
        if (command.priority() == null || command.priority() < 0) {
            throw new InvalidRequestException("Stage priority must not be negative");
        }
        ProcurementRequisitionStage stage = new ProcurementRequisitionStage();
        stage.setName(command.name().trim());
        stage.setPriority(command.priority());
        return stageRepository.save(stage);
    }

    @Override
    public ProcurementRequisitionStage updateStage(Long id, CreateRequisitionStageCommand command) {
        ProcurementRequisitionStage stage = requireStage(id);
        if (command == null || !StringUtils.hasText(command.name())) {
            throw new InvalidRequestException("Stage name is required");
        }
        if (command.priority() == null || command.priority() < 0) {
            throw new InvalidRequestException("Stage priority must not be negative");
        }
        stage.setName(command.name().trim());
        stage.setPriority(command.priority());
        return stageRepository.save(stage);
    }

    @Override
    public void deleteStage(Long id) {
        ProcurementRequisitionStage stage = requireStage(id);
        if (headerRepository.existsByStage_IdAndDeletedFalse(id)) {
            throw new InvalidRequestException("Requisition stage cannot be deleted because it is assigned to requisitions");
        }
        stage.setDeleted(true);
        stageRepository.save(stage);
    }

    @Override
    public ProcurementRequisitionStageApprover addStageApprover(Long stageId,
                                                                AddRequisitionStageApproverCommand command) {
        ProcurementRequisitionStage stage = requireStage(stageId);
        if (command == null || command.employeeId() == null) {
            throw new InvalidRequestException("Employee is required for a stage approver");
        }
        HumanResourceEmployee employee = employeeRepository.findById(command.employeeId())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Employee not found with id: " + command.employeeId()));
        ProcurementRequisitionStageApprover approver = new ProcurementRequisitionStageApprover();
        approver.setStage(stage);
        approver.setApprover(employee);
        return stageApproverRepository.save(approver);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementRequisitionStageApprover> listStageApprovers(Long stageId) {
        requireStage(stageId);
        return stageApproverRepository.findByStageIdOrderByIdAsc(stageId);
    }

    private void requireStageApprovalComplete(ProcurementRequisitionLine line) {
        ProcurementRequisitionHeader header = line.getHeader();
        if (header == null || header.getStatus() == null
                || !STATUS_APPROVED.equalsIgnoreCase(header.getStatus())) {
            throw new InvalidRequestException(
                    "Requisition must complete all approval stages before lines can be approved or rejected");
        }
    }

    private ProcurementRequisitionLine buildLine(ProcurementRequisitionHeader header,
                                                 CreateRequisitionLineCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Requisition line cannot be null");
        }
        String specification = requiredText(command.itemSpecification(), "Item specification");
        BigDecimal quantity = nonNull(command.quantity());
        if (quantity.signum() < 0) {
            throw new InvalidRequestException("Requisition quantity cannot be negative");
        }
        BigDecimal unitCost = nonNull(command.unitCost());
        if (unitCost.signum() < 0) {
            throw new InvalidRequestException("Requisition unit cost cannot be negative");
        }

        ProcurementRequisitionLine line = new ProcurementRequisitionLine();
        line.setHeader(header);
        line.setItemSpecification(specification);
        line.setQuantity(quantity);
        line.setUnitCost(unitCost);
        line.setTotalCost(quantity.multiply(unitCost).setScale(4, RoundingMode.HALF_UP));
        line.setItemUnit(resolveItemUnit(command.itemUnitId()));
        line.setUnitOfMeasure(resolveUnitOfMeasure(command.unitOfMeasureId()));
        VoteLine voteLine = resolveVoteLine(command.voteLineId(), command.voteCode());
        line.setVoteLine(voteLine);
        line.setVoteCode(voteLine != null ? voteLine.getVoteCode() : trimToNull(command.voteCode()));
        line.setStatus(STATUS_PENDING);
        line.setPriority(command.priority() == null ? 0 : command.priority());
        line.setComments(trimToNull(command.comments()));
        line.setAttachmentPath(trimToNull(command.attachmentPath()));
        line.setFundType(trimToNull(command.fundType()));
        return line;
    }

    private void debitBudgetAndVoteLines(ProcurementRequisitionHeader header,
                                         List<ProcurementRequisitionLine> lines,
                                         BigDecimal total) {
        if (header.getBudgetId() != null && total.signum() > 0) {
            FinanceBudget budget = financeBudgetRepository.findByIdAndDeletedFalse(header.getBudgetId())
                    .orElseThrow(() -> new RecordNotFoundException("Budget not found: " + header.getBudgetId()));
            String budgetType = budget.getBudgetType() == null ? "GENERAL" : budget.getBudgetType();
            if (!"PROCUREMENT".equalsIgnoreCase(budgetType) && !"GENERAL".equalsIgnoreCase(budgetType)) {
                throw new InvalidRequestException("Selected budget cannot be used for procurement requisitions");
            }
            if (!"ACTIVE".equalsIgnoreCase(budget.getStatus())) {
                throw new InvalidRequestException("Selected procurement budget is not active");
            }
            BigDecimal remaining = nonNull(budget.getBudgetAmount()).subtract(nonNull(budget.getConsumedAmount()));
            if (remaining.compareTo(total) < 0) {
                throw new InvalidRequestException("Insufficient procurement budget '" + budget.getName()
                        + "': available " + remaining.toPlainString()
                        + ", required " + total.toPlainString());
            }
            budget.setConsumedAmount(nonNull(budget.getConsumedAmount()).add(total));
            financeBudgetRepository.save(budget);
        }

        for (ProcurementRequisitionLine line : lines) {
            BigDecimal amount = nonNull(line.getTotalCost());
            VoteLine vote = line.getVoteLine();
            if (vote == null || amount.signum() <= 0) {
                continue;
            }
            BigDecimal available = voteLineService.availableBalance(vote.getId());
            if (available.compareTo(amount) < 0) {
                throw new InvalidRequestException("Insufficient balance on vote line " + vote.getVoteCode()
                        + ": available " + available.toPlainString()
                        + ", required " + amount.toPlainString());
            }
            voteLineService.recordDebit(vote, amount, SOURCE_REQUISITION, String.valueOf(line.getId()),
                    LEDGER_PENDING, "Requisition #" + header.getId() + " - " + line.getItemSpecification(),
                    header.getRequisitionDate());
        }
    }

    private void releaseBudgetAndVoteCommitment(ProcurementRequisitionLine line, String actor) {
        ProcurementRequisitionHeader header = line.getHeader();
        BigDecimal amount = nonNull(line.getTotalCost());
        if (header != null && header.getBudgetId() != null && amount.signum() > 0) {
            financeBudgetRepository.findByIdAndDeletedFalse(header.getBudgetId()).ifPresent(budget -> {
                BigDecimal consumed = nonNull(budget.getConsumedAmount()).subtract(amount);
                budget.setConsumedAmount(consumed.signum() < 0 ? BigDecimal.ZERO : consumed);
                financeBudgetRepository.save(budget);
            });
        }
        if (line.getId() != null) {
            voteLineService.reverseEntries(SOURCE_REQUISITION, String.valueOf(line.getId()));
        }
    }

    private VoteLine resolveVoteLine(Long voteLineId, String voteCode) {
        if (voteLineId != null) {
            VoteLine line = voteLineService.requireEntity(voteLineId);
            if (!line.isActive() || (line.getStatus() != null
                    && !"ACTIVE".equalsIgnoreCase(line.getStatus()))) {
                throw new InvalidRequestException("Vote line " + line.getVoteCode() + " is not active");
            }
            return line;
        }
        if (StringUtils.hasText(voteCode)) {
            return voteLineService.requireActiveByCode(voteCode.trim());
        }
        return null;
    }

    private void recordHistory(ProcurementRequisitionHeader requisition,
                               ProcurementRequisitionLine line,
                               ProcurementRequisitionStage stage,
                               String approver,
                               String comment,
                               ApprovalStatus outcome) {
        ProcurementRequisitionHistory history = new ProcurementRequisitionHistory();
        history.setRequisition(requisition);
        history.setLine(line);
        history.setStage(stage);
        history.setApprover(trimToNull(approver));
        history.setActionDate(LocalDate.now());
        history.setOutcome(outcome);
        history.setComment(trimToNull(comment));
        history.setActive(true);
        history.setDeleted(false);
        historyRepository.save(history);
    }

    private ProcurementItemUnit resolveItemUnit(Long itemUnitId) {
        if (itemUnitId == null) {
            return null;
        }
        return itemUnitRepository.findById(itemUnitId)
                .filter(unit -> !unit.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Item unit not found with id: " + itemUnitId));
    }

    private UnitOfMeasurement resolveUnitOfMeasure(Long unitOfMeasureId) {
        if (unitOfMeasureId == null) {
            return null;
        }
        return unitOfMeasurementDao.findById(unitOfMeasureId)
                .filter(unit -> !unit.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Unit of measurement not found with id: " + unitOfMeasureId));
    }

    private ProcurementRequisitionHeader requireHeader(Long id) {
        ProcurementRequisitionHeader header = headerRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Requisition not found with id: " + id));
        if (header.isDeleted()) {
            throw new RecordNotFoundException("Requisition not found with id: " + id);
        }
        return header;
    }

    private ProcurementRequisitionLine requireLine(Long id) {
        ProcurementRequisitionLine line = lineRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Requisition line not found with id: " + id));
        if (line.isDeleted()) {
            throw new RecordNotFoundException("Requisition line not found with id: " + id);
        }
        return line;
    }

    private ProcurementRequisitionStage requireStage(Long id) {
        ProcurementRequisitionStage stage = stageRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException(
                        "Requisition stage not found with id: " + id));
        if (stage.isDeleted()) {
            throw new RecordNotFoundException("Requisition stage not found with id: " + id);
        }
        return stage;
    }

    private String actor(DecisionCommand command) {
        if (command != null && StringUtils.hasText(command.approver())) {
            return command.approver().trim();
        }
        return actor();
    }

    private String approverName(RequisitionDecisionCommand command) {
        if (command != null && StringUtils.hasText(command.approver())) {
            return command.approver().trim();
        }
        return actor();
    }

    private String actor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null || authentication.getName() == null
                ? "system" : authentication.getName();
    }

    private int priority(ProcurementRequisitionStage stage) {
        return stage == null || stage.getPriority() == null ? 0 : stage.getPriority();
    }

    private String comments(DecisionCommand command) {
        return command == null ? null : trimToNull(command.comments());
    }

    private BigDecimal nonNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String requiredText(String value, String field) {
        if (!StringUtils.hasText(value)) {
            throw new InvalidRequestException(field + " is required");
        }
        return value.trim();
    }
}
