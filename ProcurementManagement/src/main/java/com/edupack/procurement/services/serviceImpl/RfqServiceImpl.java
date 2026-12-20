package com.edupack.procurement.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.commons.enums.ApprovalStatus;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.procurement.Model.ProcurementRequisitionLine;
import com.edupack.procurement.Model.ProcurementRfqHeader;
import com.edupack.procurement.Model.ProcurementRfqHistory;
import com.edupack.procurement.Model.ProcurementRfqLine;
import com.edupack.procurement.Model.ProcurementRfqResponse;
import com.edupack.procurement.Model.ProcurementRfqStage;
import com.edupack.procurement.Model.ProcurementRfqStageApprover;
import com.edupack.procurement.Model.ProcurementSupplier;
import com.edupack.procurement.Repositories.ProcurementRequisitionLineRepository;
import com.edupack.procurement.Repositories.ProcurementRfqHeaderRepository;
import com.edupack.procurement.Repositories.ProcurementRfqHistoryRepository;
import com.edupack.procurement.Repositories.ProcurementRfqLineRepository;
import com.edupack.procurement.Repositories.ProcurementRfqResponseRepository;
import com.edupack.procurement.Repositories.ProcurementRfqStageApproverRepository;
import com.edupack.procurement.Repositories.ProcurementRfqStageRepository;
import com.edupack.procurement.Repositories.ProcurementSupplierRepository;
import com.edupack.procurement.services.RfqService;
import com.edupack.procurement.services.commands.AddRfqStageApproverCommand;
import com.edupack.procurement.services.commands.CreateRfqCommand;
import com.edupack.procurement.services.commands.CreateRfqResponseCommand;
import com.edupack.procurement.services.commands.CreateRfqStageCommand;
import com.edupack.procurement.services.commands.RfqDecisionCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RfqServiceImpl implements RfqService {

    private static final String STATUS_OPEN = "OPEN";
    private static final String STATUS_CLOSED = "CLOSED";
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final String LINE_STATUS_OPEN = "OPEN";
    private static final String LINE_STATUS_ACTIVE = "ACTIVE";
    private static final String REJECTED = "REJECTED";

    private final ProcurementRfqHeaderRepository rfqHeaderRepository;
    private final ProcurementRfqLineRepository rfqLineRepository;
    private final ProcurementRfqResponseRepository rfqResponseRepository;
    private final ProcurementRequisitionLineRepository requisitionLineRepository;
    private final ProcurementSupplierRepository supplierRepository;
    private final ProcurementRfqStageRepository rfqStageRepository;
    private final ProcurementRfqStageApproverRepository rfqStageApproverRepository;
    private final ProcurementRfqHistoryRepository rfqHistoryRepository;
    private final HumanResourceEmployeeRepository employeeRepository;

    @Override
    public ProcurementRfqHeader create(CreateRfqCommand command) {
        if (command == null) {
            throw new InvalidRequestException("RFQ payload is required");
        }
        List<Long> requisitionLineIds = command.requisitionLineIds();
        if (requisitionLineIds == null || requisitionLineIds.isEmpty()) {
            throw new InvalidRequestException("At least one requisition line is required to create an RFQ");
        }
        if (command.startDate() != null && command.endDate() != null
                && command.endDate().isBefore(command.startDate())) {
            throw new InvalidRequestException("RFQ end date cannot be before start date");
        }

        ProcurementRfqStage firstStage = rfqStageRepository.findFirstByDeletedFalseOrderByPriorityAscIdAsc().orElse(null);

        ProcurementRfqHeader header = new ProcurementRfqHeader();
        header.setRfqNumber(generateRfqNumber());
        header.setStartDate(command.startDate());
        header.setEndDate(command.endDate());
        header.setCategory(trimToNull(command.category()));
        header.setDescription(trimToNull(command.description()));
        header.setStage(firstStage);
        header.setStatus(firstStage != null ? STATUS_PENDING : STATUS_OPEN);
        header = rfqHeaderRepository.save(header);

        recordHistory(header, firstStage, actor(), "RFQ created", ApprovalStatus.PENDING);

        for (Long lineId : requisitionLineIds) {
            if (lineId == null) {
                throw new InvalidRequestException("Requisition line id cannot be null");
            }
            ProcurementRequisitionLine requisitionLine = requisitionLineRepository.findById(lineId)
                    .orElseThrow(() -> new RecordNotFoundException(
                            "Requisition line not found with id: " + lineId));
            if (requisitionLine.isDeleted()) {
                throw new RecordNotFoundException("Requisition line not found with id: " + lineId);
            }
            if (REJECTED.equalsIgnoreCase(requisitionLine.getStatus())) {
                throw new InvalidRequestException(
                        "Requisition line " + lineId + " was rejected and cannot be added to an RFQ");
            }

            ProcurementRfqLine rfqLine = new ProcurementRfqLine();
            rfqLine.setHeader(header);
            rfqLine.setRequisitionLine(requisitionLine);
            rfqLine.setUnitCost(requisitionLine.getUnitCost());
            rfqLine.setQuantity(requisitionLine.getQuantity());
            rfqLine.setTotalCost(requisitionLine.getTotalCost());
            rfqLine.setStatus(LINE_STATUS_ACTIVE);
            rfqLineRepository.save(rfqLine);

            requisitionLine.setStatus(LINE_STATUS_OPEN);
            requisitionLineRepository.save(requisitionLine);
        }
        return header;
    }

    @Override
    @Transactional(readOnly = true)
    public ProcurementRfqHeader findById(Long id) {
        return requireRfq(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProcurementRfqHeader> findAll(Pageable pageable) {
        return rfqHeaderRepository.findByDeletedFalse(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementRfqLine> findLines(Long rfqId) {
        requireRfq(rfqId);
        return rfqLineRepository.findByHeaderIdOrderByIdAsc(rfqId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementRfqResponse> findResponses(Long rfqId) {
        requireRfq(rfqId);
        return rfqResponseRepository.findByHeaderIdOrderByIdDesc(rfqId);
    }

    @Override
    public ProcurementRfqResponse addResponse(Long rfqId, CreateRfqResponseCommand command) {
        if (command == null) {
            throw new InvalidRequestException("RFQ response payload is required");
        }
        ProcurementRfqHeader header = requireRfq(rfqId);
        if (!STATUS_OPEN.equalsIgnoreCase(header.getStatus())) {
            throw new InvalidRequestException("RFQ " + header.getRfqNumber() + " is not OPEN");
        }
        if (command.supplierId() == null) {
            throw new InvalidRequestException("Supplier is required for an RFQ response");
        }
        ProcurementSupplier supplier = supplierRepository.findById(command.supplierId())
                .filter(existing -> !existing.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Supplier not found with id: " + command.supplierId()));

        ProcurementRfqResponse response = new ProcurementRfqResponse();
        response.setHeader(header);
        response.setSupplier(supplier);
        response.setQuoteUrl(trimToNull(command.quoteUrl()));
        response.setDateReceived(command.dateReceived());
        response.setNotes(trimToNull(command.notes()));
        response.setStatus(LINE_STATUS_ACTIVE);
        return rfqResponseRepository.save(response);
    }

    @Override
    public ProcurementRfqHeader close(Long rfqId) {
        ProcurementRfqHeader header = requireRfq(rfqId);
        if (!STATUS_OPEN.equalsIgnoreCase(header.getStatus())) {
            throw new InvalidRequestException("Only OPEN RFQs can be closed");
        }
        header.setStatus(STATUS_CLOSED);
        return rfqHeaderRepository.save(header);
    }

    @Override
    public ProcurementRfqHeader approve(Long rfqId, RfqDecisionCommand command) {
        ProcurementRfqHeader header = requireRfq(rfqId);
        if (!STATUS_PENDING.equalsIgnoreCase(header.getStatus())) {
            throw new InvalidRequestException("Only RFQs pending approval can be approved");
        }
        String approver = approverName(command);
        String comment = command == null ? null : trimToNull(command.comment());
        ProcurementRfqStage current = header.getStage();

        ProcurementRfqStage next = rfqStageRepository.findByDeletedFalseOrderByPriorityAscIdAsc().stream()
                .filter(stage -> current == null || priority(stage) > priority(current))
                .findFirst()
                .orElse(null);

        recordHistory(header, current, approver, comment, ApprovalStatus.APPROVED);

        if (next != null) {
            header.setStage(next);
            header.setStatus(STATUS_PENDING);
        } else {
            header.setStatus(STATUS_OPEN);
        }
        return rfqHeaderRepository.save(header);
    }

    @Override
    public ProcurementRfqHeader reject(Long rfqId, RfqDecisionCommand command) {
        ProcurementRfqHeader header = requireRfq(rfqId);
        if (!STATUS_PENDING.equalsIgnoreCase(header.getStatus())) {
            throw new InvalidRequestException("Only RFQs pending approval can be rejected");
        }
        String approver = approverName(command);
        String comment = command == null ? null : trimToNull(command.comment());
        recordHistory(header, header.getStage(), approver, comment, ApprovalStatus.REJECTED);
        header.setStatus(STATUS_REJECTED);
        return rfqHeaderRepository.save(header);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementRfqStage> listStages() {
        return rfqStageRepository.findByDeletedFalseOrderByPriorityAscIdAsc();
    }

    @Override
    public ProcurementRfqStage createStage(CreateRfqStageCommand command) {
        if (command == null || !StringUtils.hasText(command.name())) {
            throw new InvalidRequestException("Stage name is required");
        }
        if (command.priority() == null || command.priority() < 0) {
            throw new InvalidRequestException("Stage priority must not be negative");
        }
        ProcurementRfqStage stage = new ProcurementRfqStage();
        stage.setName(command.name().trim());
        stage.setPriority(command.priority());
        return rfqStageRepository.save(stage);
    }

    @Override
    public ProcurementRfqStage updateStage(Long id, CreateRfqStageCommand command) {
        ProcurementRfqStage stage = requireStage(id);
        if (command == null || !StringUtils.hasText(command.name())) {
            throw new InvalidRequestException("Stage name is required");
        }
        if (command.priority() == null || command.priority() < 0) {
            throw new InvalidRequestException("Stage priority must not be negative");
        }
        stage.setName(command.name().trim());
        stage.setPriority(command.priority());
        return rfqStageRepository.save(stage);
    }

    @Override
    public void deleteStage(Long id) {
        ProcurementRfqStage stage = requireStage(id);
        if (rfqHeaderRepository.existsByStage_IdAndDeletedFalse(id)) {
            throw new InvalidRequestException("RFQ stage cannot be deleted because it is assigned to RFQs");
        }
        stage.setDeleted(true);
        rfqStageRepository.save(stage);
    }

    @Override
    public ProcurementRfqStageApprover addStageApprover(Long stageId, AddRfqStageApproverCommand command) {
        ProcurementRfqStage stage = requireStage(stageId);
        if (command == null || command.employeeId() == null) {
            throw new InvalidRequestException("Employee is required for a stage approver");
        }
        HumanResourceEmployee employee = employeeRepository.findById(command.employeeId())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Employee not found with id: " + command.employeeId()));
        ProcurementRfqStageApprover approver = new ProcurementRfqStageApprover();
        approver.setStage(stage);
        approver.setApprover(employee);
        return rfqStageApproverRepository.save(approver);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementRfqStageApprover> listStageApprovers(Long stageId) {
        requireStage(stageId);
        return rfqStageApproverRepository.findByStageIdOrderByIdAsc(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementRfqHistory> history(Long rfqId) {
        requireRfq(rfqId);
        return rfqHistoryRepository.findByRfqIdOrderByIdAsc(rfqId);
    }

    private void recordHistory(ProcurementRfqHeader rfq, ProcurementRfqStage stage,
                               String approver, String comment, ApprovalStatus outcome) {
        ProcurementRfqHistory history = new ProcurementRfqHistory();
        history.setRfq(rfq);
        history.setStage(stage);
        history.setApprover(trimToNull(approver));
        history.setActionDate(LocalDate.now());
        history.setOutcome(outcome);
        history.setComment(comment);
        history.setActive(true);
        history.setDeleted(false);
        rfqHistoryRepository.save(history);
    }

    private String approverName(RfqDecisionCommand command) {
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

    private int priority(ProcurementRfqStage stage) {
        return stage == null || stage.getPriority() == null ? 0 : stage.getPriority();
    }

    private String generateRfqNumber() {
        String prefix = "RFQ-" + Year.now().getValue() + "-";
        long sequence = rfqHeaderRepository.countByRfqNumberStartingWith(prefix) + 1;
        String candidate;
        do {
            candidate = prefix + sequence;
            sequence++;
        } while (rfqHeaderRepository.existsByRfqNumber(candidate));
        return candidate;
    }

    private ProcurementRfqHeader requireRfq(Long id) {
        ProcurementRfqHeader header = rfqHeaderRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("RFQ not found with id: " + id));
        if (header.isDeleted()) {
            throw new RecordNotFoundException("RFQ not found with id: " + id);
        }
        return header;
    }

    private ProcurementRfqStage requireStage(Long id) {
        ProcurementRfqStage stage = rfqStageRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("RFQ stage not found with id: " + id));
        if (stage.isDeleted()) {
            throw new RecordNotFoundException("RFQ stage not found with id: " + id);
        }
        return stage;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
