package com.edupack.procurement.services.serviceImpl;

import com.edupack.commons.enums.ApprovalStatus;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.procurement.Model.ProcurementComparativeSchedule;
import com.edupack.procurement.Model.ProcurementOrderHeader;
import com.edupack.procurement.Model.ProcurementOrderHistory;
import com.edupack.procurement.Model.ProcurementOrderLine;
import com.edupack.procurement.Model.ProcurementRequisitionHeader;
import com.edupack.procurement.Model.ProcurementRequisitionHistory;
import com.edupack.procurement.Model.ProcurementRequisitionLine;
import com.edupack.procurement.Model.ProcurementRfqHeader;
import com.edupack.procurement.Model.ProcurementRfqLine;
import com.edupack.procurement.Model.ProcurementSupplier;
import com.edupack.procurement.Repositories.ProcurementComparativeScheduleRepository;
import com.edupack.procurement.Repositories.ProcurementOrderHeaderRepository;
import com.edupack.procurement.Repositories.ProcurementOrderHistoryRepository;
import com.edupack.procurement.Repositories.ProcurementOrderLineRepository;
import com.edupack.procurement.Repositories.ProcurementRequisitionHistoryRepository;
import com.edupack.procurement.Repositories.ProcurementRfqLineRepository;
import com.edupack.procurement.Repositories.ProcurementSupplierRepository;
import com.edupack.procurement.services.ComparativeService;
import com.edupack.procurement.services.commands.CreateComparativeCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ComparativeServiceImpl implements ComparativeService {

    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_RECOMMENDED = "RECOMMENDED";
    private static final String STATUS_AWARDED = "AWARDED";
    private static final String ORDER_STATUS_PENDING = "PENDING";
    private static final BigDecimal VAT_RATE = new BigDecimal("0.145");

    private final ProcurementComparativeScheduleRepository comparativeRepository;
    private final ProcurementRfqLineRepository rfqLineRepository;
    private final ProcurementSupplierRepository supplierRepository;
    private final ProcurementRequisitionHistoryRepository requisitionHistoryRepository;
    private final ProcurementOrderHeaderRepository orderHeaderRepository;
    private final ProcurementOrderLineRepository orderLineRepository;
    private final ProcurementOrderHistoryRepository orderHistoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ProcurementComparativeSchedule> findByRfq(Long rfqId) {
        return comparativeRepository.findByHeaderIdOrderByIdAsc(rfqId);
    }

    @Override
    public ProcurementComparativeSchedule recordComparative(Long rfqLineId, CreateComparativeCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Comparative schedule payload is required");
        }
        ProcurementRfqLine rfqLine = requireRfqLine(rfqLineId);
        if (command.supplierId() == null) {
            throw new InvalidRequestException("Supplier is required for a comparative schedule");
        }
        ProcurementSupplier supplier = supplierRepository.findById(command.supplierId())
                .filter(existing -> !existing.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Supplier not found with id: " + command.supplierId()));
        if (comparativeRepository.existsByRfqLineIdAndSupplierId(rfqLineId, supplier.getId())) {
            throw new InvalidRequestException("A comparative quote already exists for supplier "
                    + supplier.getName() + " on RFQ line " + rfqLineId);
        }
        BigDecimal amountQuoted = command.amountQuoted();
        if (amountQuoted == null || amountQuoted.signum() < 0) {
            throw new InvalidRequestException("Quoted amount must be zero or greater");
        }

        ProcurementComparativeSchedule comparative = new ProcurementComparativeSchedule();
        comparative.setHeader(rfqLine.getHeader());
        comparative.setRfqLine(rfqLine);
        comparative.setRequisitionLineId(rfqLine.getRequisitionLine() == null
                ? null : rfqLine.getRequisitionLine().getId());
        comparative.setSupplier(supplier);
        comparative.setAmountQuoted(amountQuoted);
        comparative.setTax(trimToNull(command.tax()));
        comparative.setPaymentTerms(trimToNull(command.paymentTerms()));
        comparative.setQuoteValidity(trimToNull(command.quoteValidity()));
        comparative.setDeliveryPeriod(trimToNull(command.deliveryPeriod()));
        comparative.setHasVat(trimToNull(command.hasVat()));
        comparative.setHasPraz(trimToNull(command.hasPraz()));
        comparative.setHasTax(trimToNull(command.hasTax()));
        comparative.setHasSpecs(trimToNull(command.hasSpecs()));
        comparative.setStatus(STATUS_ACTIVE);
        return comparativeRepository.save(comparative);
    }

    @Override
    public ProcurementComparativeSchedule recommend(Long id) {
        ProcurementComparativeSchedule comparative = requireComparative(id);
        ProcurementRfqLine rfqLine = comparative.getRfqLine();
        if (rfqLine == null) {
            throw new InvalidRequestException("Comparative schedule is not linked to an RFQ line");
        }
        if (comparative.getSupplier() == null) {
            throw new InvalidRequestException("Comparative schedule is not linked to a supplier");
        }

        rfqLine.setInitialSupplier(comparative.getSupplier());
        rfqLineRepository.save(rfqLine);

        ProcurementRequisitionLine requisitionLine = rfqLine.getRequisitionLine();
        if (requisitionLine != null) {
            ProcurementRequisitionHistory history = new ProcurementRequisitionHistory();
            history.setRequisition(requisitionLine.getHeader());
            history.setLine(requisitionLine);
            history.setOutcome(ApprovalStatus.APPROVED);
            history.setActionDate(LocalDate.now());
            history.setComment("Supplier " + comparative.getSupplier().getName()
                    + " recommended for RFQ line " + rfqLine.getId());
            requisitionHistoryRepository.save(history);
        }

        comparative.setStatus(STATUS_RECOMMENDED);
        return comparativeRepository.save(comparative);
    }

    @Override
    public ProcurementOrderHeader award(Long id) {
        ProcurementComparativeSchedule comparative = requireComparative(id);
        if (STATUS_AWARDED.equalsIgnoreCase(comparative.getStatus())) {
            throw new InvalidRequestException("Comparative schedule " + id + " has already been awarded");
        }
        ProcurementRfqLine rfqLine = comparative.getRfqLine();
        if (rfqLine == null) {
            throw new InvalidRequestException("Comparative schedule is not linked to an RFQ line");
        }
        ProcurementSupplier supplier = comparative.getSupplier();
        if (supplier == null) {
            throw new InvalidRequestException("Comparative schedule is not linked to a supplier");
        }
        if (rfqLine.getFinalSupplier() != null
                && !rfqLine.getFinalSupplier().getId().equals(supplier.getId())) {
            throw new InvalidRequestException("RFQ line " + rfqLine.getId()
                    + " has already been awarded to another supplier");
        }

        ProcurementRequisitionLine requisitionLine = rfqLine.getRequisitionLine();
        ProcurementRequisitionHeader requisitionHeader = requisitionLine == null
                ? null : requisitionLine.getHeader();
        BigDecimal totalAmount = nonNull(comparative.getAmountQuoted());
        BigDecimal taxAmount = taxFor(totalAmount, comparative.getHasVat());

        ProcurementOrderHeader order = new ProcurementOrderHeader();
        order.setOrderNumber(generateOrderNumber());
        order.setOrderDate(LocalDate.now());
        order.setSupplier(supplier);
        order.setDepartmentId(requisitionHeader == null ? null : requisitionHeader.getDepartmentId());
        order.setOrderType("RFQ");
        order.setVoteCode(requisitionLine == null ? null : requisitionLine.getVoteCode());
        order.setPaymentType(comparative.getPaymentTerms());
        order.setPaymentStatus(ORDER_STATUS_PENDING);
        order.setDeliveryStatus(ORDER_STATUS_PENDING);
        order.setStatus(ORDER_STATUS_PENDING);
        ProcurementRfqHeader rfqHeader = rfqLine.getHeader();
        order.setNotes(rfqHeader == null ? "Awarded from comparative schedule " + comparative.getId()
                : "Awarded from RFQ " + rfqHeader.getRfqNumber());
        order.setValidity(truncate(comparative.getQuoteValidity(), 64));
        order.setTotalAmount(totalAmount);
        order.setTaxAmount(taxAmount);
        order = orderHeaderRepository.save(order);

        BigDecimal quantity = nonNull(rfqLine.getQuantity());
        if (quantity.signum() <= 0) {
            quantity = BigDecimal.ONE;
        }
        BigDecimal unitCost = quantity.compareTo(BigDecimal.ONE) == 0
                ? totalAmount
                : totalAmount.divide(quantity, 4, RoundingMode.HALF_UP);

        ProcurementOrderLine orderLine = new ProcurementOrderLine();
        orderLine.setHeader(order);
        orderLine.setRequisitionLineId(requisitionLine == null ? null : requisitionLine.getId());
        orderLine.setUnitCost(unitCost);
        orderLine.setQuantity(quantity);
        orderLine.setTotalCost(totalAmount);
        orderLine.setTaxAmount(taxAmount);
        orderLine.setStatus(STATUS_ACTIVE);
        orderLineRepository.save(orderLine);

        ProcurementOrderHistory history = new ProcurementOrderHistory();
        history.setHeader(order);
        history.setStage("AWARD");
        history.setOutcome("CREATED");
        history.setComments("Created from comparative schedule " + comparative.getId());
        orderHistoryRepository.save(history);

        rfqLine.setFinalSupplier(supplier);
        rfqLineRepository.save(rfqLine);

        comparative.setStatus(STATUS_AWARDED);
        comparativeRepository.save(comparative);
        return order;
    }

    private ProcurementComparativeSchedule requireComparative(Long id) {
        ProcurementComparativeSchedule comparative = comparativeRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException(
                        "Comparative schedule not found with id: " + id));
        if (comparative.isDeleted()) {
            throw new RecordNotFoundException("Comparative schedule not found with id: " + id);
        }
        return comparative;
    }

    private ProcurementRfqLine requireRfqLine(Long id) {
        ProcurementRfqLine line = rfqLineRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("RFQ line not found with id: " + id));
        if (line.isDeleted()) {
            throw new RecordNotFoundException("RFQ line not found with id: " + id);
        }
        return line;
    }

    private BigDecimal taxFor(BigDecimal amount, String hasVat) {
        if (hasVat != null && "YES".equalsIgnoreCase(hasVat.trim())) {
            return amount.multiply(VAT_RATE).setScale(4, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    private String generateOrderNumber() {
        String prefix = "PO-" + Year.now().getValue() + "-";
        long sequence = orderHeaderRepository.countByOrderNumberStartingWith(prefix) + 1;
        String candidate;
        do {
            candidate = prefix + sequence;
            sequence++;
        } while (orderHeaderRepository.existsByOrderNumber(candidate));
        return candidate;
    }

    private BigDecimal nonNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String truncate(String value, int maxLength) {
        String trimmed = trimToNull(value);
        if (trimmed == null || trimmed.length() <= maxLength) {
            return trimmed;
        }
        return trimmed.substring(0, maxLength);
    }
}
