package com.edupack.procurement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.procurement.Model.ProcurementOrderAttachment;
import com.edupack.procurement.Model.ProcurementOrderCondition;
import com.edupack.procurement.Model.ProcurementOrderHeader;
import com.edupack.procurement.Model.ProcurementOrderHistory;
import com.edupack.procurement.Model.ProcurementOrderLine;
import com.edupack.procurement.Repositories.ProcurementOrderAttachmentRepository;
import com.edupack.procurement.Repositories.ProcurementOrderConditionRepository;
import com.edupack.procurement.Repositories.ProcurementOrderHeaderRepository;
import com.edupack.procurement.Repositories.ProcurementOrderHistoryRepository;
import com.edupack.procurement.Repositories.ProcurementOrderLineRepository;
import com.edupack.procurement.services.OrderService;
import com.edupack.procurement.services.commands.CreateOrderAttachmentCommand;
import com.edupack.procurement.services.commands.CreateOrderConditionCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_PM_APPROVED = "PM_APPROVED";
    private static final String STATUS_CANCELLED = "CANCELLED";

    private final ProcurementOrderHeaderRepository orderHeaderRepository;
    private final ProcurementOrderLineRepository orderLineRepository;
    private final ProcurementOrderConditionRepository orderConditionRepository;
    private final ProcurementOrderAttachmentRepository orderAttachmentRepository;
    private final ProcurementOrderHistoryRepository orderHistoryRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<ProcurementOrderHeader> findAll(Pageable pageable) {
        return orderHeaderRepository.findByDeletedFalse(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public ProcurementOrderHeader findById(Long id) {
        return requireOrder(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementOrderLine> findLines(Long orderId) {
        requireOrder(orderId);
        return orderLineRepository.findByHeaderIdOrderByIdAsc(orderId);
    }

    @Override
    public ProcurementOrderHeader submitToVoucher(Long id) {
        ProcurementOrderHeader order = requireOrder(id);
        if (!STATUS_PENDING.equalsIgnoreCase(order.getStatus())) {
            throw new InvalidRequestException("Only PENDING orders can be submitted to voucher");
        }
        order.setStatus(STATUS_PM_APPROVED);
        order = orderHeaderRepository.save(order);
        saveHistory(order, "VOUCHER_SUBMISSION", STATUS_PM_APPROVED,
                "Order submitted to voucher", null);
        return order;
    }

    @Override
    public ProcurementOrderHeader cancel(Long id) {
        ProcurementOrderHeader order = requireOrder(id);
        if (!STATUS_PENDING.equalsIgnoreCase(order.getStatus())) {
            throw new InvalidRequestException("Only PENDING orders can be cancelled");
        }
        order.setStatus(STATUS_CANCELLED);
        order = orderHeaderRepository.save(order);
        saveHistory(order, "CANCELLATION", STATUS_CANCELLED, "Order cancelled", null);
        return order;
    }

    @Override
    public ProcurementOrderCondition addCondition(Long orderId, CreateOrderConditionCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Order condition payload is required");
        }
        ProcurementOrderHeader order = requireOrder(orderId);
        ProcurementOrderCondition condition = new ProcurementOrderCondition();
        condition.setHeader(order);
        condition.setConditionText(requiredText(command.conditionText(), "Condition text"));
        return orderConditionRepository.save(condition);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementOrderCondition> findConditions(Long orderId) {
        requireOrder(orderId);
        return orderConditionRepository.findByHeaderIdOrderByIdAsc(orderId);
    }

    @Override
    public ProcurementOrderAttachment addAttachment(Long orderId, CreateOrderAttachmentCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Order attachment payload is required");
        }
        ProcurementOrderHeader order = requireOrder(orderId);
        ProcurementOrderAttachment attachment = new ProcurementOrderAttachment();
        attachment.setHeader(order);
        attachment.setName(requiredText(command.name(), "Attachment name"));
        attachment.setPath(requiredText(command.path(), "Attachment path"));
        return orderAttachmentRepository.save(attachment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementOrderAttachment> findAttachments(Long orderId) {
        requireOrder(orderId);
        return orderAttachmentRepository.findByHeaderIdOrderByIdAsc(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementOrderHistory> findHistory(Long orderId) {
        requireOrder(orderId);
        return orderHistoryRepository.findByHeaderIdOrderByCreatedDateDesc(orderId);
    }

    private void saveHistory(ProcurementOrderHeader order, String stage, String outcome,
                             String comments, String actionedBy) {
        ProcurementOrderHistory history = new ProcurementOrderHistory();
        history.setHeader(order);
        history.setStage(stage);
        history.setOutcome(outcome);
        history.setComments(comments);
        history.setActionedBy(actionedBy);
        orderHistoryRepository.save(history);
    }

    private ProcurementOrderHeader requireOrder(Long id) {
        ProcurementOrderHeader order = orderHeaderRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Order not found with id: " + id));
        if (order.isDeleted()) {
            throw new RecordNotFoundException("Order not found with id: " + id);
        }
        return order;
    }

    private String requiredText(String value, String field) {
        if (!StringUtils.hasText(value)) {
            throw new InvalidRequestException(field + " is required");
        }
        return value.trim();
    }
}
