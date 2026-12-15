package com.edupack.procurement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.procurement.Model.ProcurementOrderHeader;
import com.edupack.procurement.Model.ProcurementOrderVariation;
import com.edupack.procurement.Repositories.ProcurementOrderHeaderRepository;
import com.edupack.procurement.Repositories.ProcurementOrderVariationRepository;
import com.edupack.procurement.services.VariationService;
import com.edupack.procurement.services.commands.CreateVariationCommand;
import com.edupack.procurement.services.commands.DecisionCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VariationServiceImpl implements VariationService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APPROVED = "APPROVED";
    private static final String STATUS_REJECTED = "REJECTED";

    private final ProcurementOrderVariationRepository variationRepository;
    private final ProcurementOrderHeaderRepository orderHeaderRepository;

    @Override
    public ProcurementOrderVariation create(Long orderId, CreateVariationCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Variation payload is required");
        }
        ProcurementOrderHeader order = requireOrder(orderId);
        BigDecimal amount = command.amount();
        if (amount == null || amount.signum() < 0) {
            throw new InvalidRequestException("Variation amount must be zero or greater");
        }
        BigDecimal orderTotal = nonNull(order.getTotalAmount());
        if (amount.compareTo(orderTotal) < 0) {
            throw new InvalidRequestException("Variation amount " + amount.toPlainString()
                    + " cannot be less than the order total " + orderTotal.toPlainString());
        }

        ProcurementOrderVariation variation = new ProcurementOrderVariation();
        variation.setHeader(order);
        variation.setAmount(amount);
        variation.setVariance(command.variance() == null
                ? amount.subtract(orderTotal) : command.variance());
        variation.setVariationDate(command.variationDate() == null
                ? LocalDate.now() : command.variationDate());
        variation.setType(trimToNull(command.type()));
        variation.setNotes(trimToNull(command.notes()));
        variation.setStatus(STATUS_PENDING);
        variation.setRequestedBy(trimToNull(command.requestedBy()));
        return variationRepository.save(variation);
    }

    @Override
    public ProcurementOrderVariation approve(Long id, DecisionCommand command) {
        ProcurementOrderVariation variation = requireVariation(id);
        if (!STATUS_PENDING.equalsIgnoreCase(variation.getStatus())) {
            throw new InvalidRequestException("Only PENDING variations can be approved");
        }
        variation.setStatus(STATUS_APPROVED);
        if (command != null && StringUtils.hasText(command.approver())) {
            variation.setApprovedBy(command.approver().trim());
        }
        variation = variationRepository.save(variation);

        ProcurementOrderHeader order = variation.getHeader();
        if (order != null && variation.getAmount() != null) {
            order.setTotalAmount(variation.getAmount());
            orderHeaderRepository.save(order);
        }
        return variation;
    }

    @Override
    public ProcurementOrderVariation reject(Long id, DecisionCommand command) {
        ProcurementOrderVariation variation = requireVariation(id);
        if (!STATUS_PENDING.equalsIgnoreCase(variation.getStatus())) {
            throw new InvalidRequestException("Only PENDING variations can be rejected");
        }
        variation.setStatus(STATUS_REJECTED);
        if (command != null && StringUtils.hasText(command.approver())) {
            variation.setApprovedBy(command.approver().trim());
        }
        return variationRepository.save(variation);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProcurementOrderVariation> findAll(Pageable pageable) {
        return variationRepository.findByDeletedFalse(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementOrderVariation> findByOrder(Long orderId) {
        requireOrder(orderId);
        return variationRepository.findByHeaderIdOrderByIdDesc(orderId);
    }

    private ProcurementOrderVariation requireVariation(Long id) {
        ProcurementOrderVariation variation = variationRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Order variation not found with id: " + id));
        if (variation.isDeleted()) {
            throw new RecordNotFoundException("Order variation not found with id: " + id);
        }
        return variation;
    }

    private ProcurementOrderHeader requireOrder(Long id) {
        ProcurementOrderHeader order = orderHeaderRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Order not found with id: " + id));
        if (order.isDeleted()) {
            throw new RecordNotFoundException("Order not found with id: " + id);
        }
        return order;
    }

    private BigDecimal nonNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
