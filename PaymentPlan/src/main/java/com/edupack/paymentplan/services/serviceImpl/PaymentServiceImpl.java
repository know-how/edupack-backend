package com.edupack.paymentplan.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.paymentplan.Model.PaymentPlan;
import com.edupack.paymentplan.Model.PaymentPlanAction;
import com.edupack.paymentplan.Model.PaymentPlanInstallment;
import com.edupack.paymentplan.Model.PaymentPlanPayment;
import com.edupack.paymentplan.Model.PaymentPlanReversal;
import com.edupack.paymentplan.Repositories.ActionRepository;
import com.edupack.paymentplan.Repositories.InstallmentRepository;
import com.edupack.paymentplan.Repositories.PaymentPlanRepository;
import com.edupack.paymentplan.Repositories.PaymentRepository;
import com.edupack.paymentplan.Repositories.ReversalRepository;
import com.edupack.paymentplan.services.PaymentService;
import com.edupack.paymentplan.services.commands.PayCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private static final String PAYMENT_STATUS_ACTIVE = "ACTIVE";
    private static final String PAYMENT_STATUS_REVERSED = "REVERSED";
    private static final String PLAN_STATUS_PENDING = "PENDING";
    private static final String PLAN_STATUS_COMPLETED = "COMPLETED";

    private final PaymentPlanRepository paymentPlanRepository;
    private final PaymentRepository paymentRepository;
    private final ReversalRepository reversalRepository;
    private final InstallmentRepository installmentRepository;
    private final ActionRepository actionRepository;

    @Override
    public PaymentPlanPayment pay(Long planId, PayCommand command) {
        PaymentPlan plan = requirePlan(planId);
        if (command == null) {
            throw new InvalidRequestException("Payment payload is required");
        }
        BigDecimal amount = command.amount();
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidRequestException("Payment amount must be greater than zero");
        }
        LocalDate datePaid = command.datePaid() == null ? LocalDate.now() : command.datePaid();
        String receiptNumber = requireText(command.receiptNumber(), "Receipt number is required");
        if (paymentRepository.existsByReceiptNumber(receiptNumber)) {
            throw new InvalidRequestException("A payment with receipt number "
                    + receiptNumber + " already exists");
        }

        PaymentPlanPayment payment = new PaymentPlanPayment();
        payment.setPlan(plan);
        payment.setAccountNumber(plan.getAccountNumber());
        payment.setDatePaid(datePaid);
        payment.setAmount(amount);
        payment.setPurpose(StringUtils.hasText(command.purpose())
                ? command.purpose().trim() : "Payment");
        payment.setReceiptNumber(receiptNumber);
        payment.setStatus(PAYMENT_STATUS_ACTIVE);
        payment.setActive(true);
        payment.setDeleted(false);
        payment = paymentRepository.save(payment);

        BigDecimal totalPaid = nonNull(paymentRepository.sumAmountByPlanIdAndStatus(
                plan.getId(), PAYMENT_STATUS_ACTIVE));
        List<PaymentPlanInstallment> installments =
                installmentRepository.findByPlanIdOrderByInstallmentNumberAsc(plan.getId());
        InstallmentAllocator.allocate(installments, totalPaid);
        installmentRepository.saveAll(installments);

        plan.setCredit(totalPaid);
        plan.setPlanStatus(totalPaid.compareTo(nonNull(plan.getDebt())) >= 0
                ? PLAN_STATUS_COMPLETED : PLAN_STATUS_PENDING);
        paymentPlanRepository.save(plan);

        recordAction(plan, "Payment", "Receipt " + receiptNumber
                + " for " + amount.toPlainString());
        return payment;
    }

    @Override
    public PaymentPlanReversal reverse(Long paymentId, String approvedBy, String reason) {
        if (paymentId == null) {
            throw new InvalidRequestException("Payment id is required");
        }
        PaymentPlanPayment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RecordNotFoundException("Payment not found: " + paymentId));
        if (!PAYMENT_STATUS_ACTIVE.equals(payment.getStatus())) {
            throw new InvalidRequestException("Payment " + paymentId + " is not ACTIVE (status: "
                    + payment.getStatus() + ")");
        }
        PaymentPlan plan = payment.getPlan();
        if (plan == null || plan.isDeleted()) {
            throw new RecordNotFoundException("Payment plan not found for payment: " + paymentId);
        }

        PaymentPlanReversal reversal = new PaymentPlanReversal();
        reversal.setPlan(plan);
        reversal.setAccountNumber(payment.getAccountNumber());
        reversal.setDatePaid(payment.getDatePaid());
        reversal.setAmount(payment.getAmount());
        reversal.setReceiptNumber(payment.getReceiptNumber());
        reversal.setPurpose(payment.getPurpose());
        reversal.setApprovedBy(trimToNull(approvedBy));
        reversal.setActive(true);
        reversal.setDeleted(false);
        reversal = reversalRepository.save(reversal);

        payment.setStatus(PAYMENT_STATUS_REVERSED);
        paymentRepository.save(payment);

        BigDecimal totalPaid = nonNull(paymentRepository.sumAmountByPlanIdAndStatus(
                plan.getId(), PAYMENT_STATUS_ACTIVE));
        List<PaymentPlanInstallment> installments =
                installmentRepository.findByPlanIdOrderByInstallmentNumberAsc(plan.getId());
        InstallmentAllocator.allocate(installments, totalPaid);
        installmentRepository.saveAll(installments);

        plan.setCredit(totalPaid);
        plan.setPlanStatus(totalPaid.compareTo(nonNull(plan.getDebt())) >= 0
                ? PLAN_STATUS_COMPLETED : PLAN_STATUS_PENDING);
        paymentPlanRepository.save(plan);

        recordAction(plan, "Payment reversed", reason);
        return reversal;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentPlanPayment> listPayments(Long planId) {
        requirePlan(planId);
        return paymentRepository.findByPlanIdOrderByDatePaidAsc(planId);
    }

    private PaymentPlan requirePlan(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Payment plan id is required");
        }
        PaymentPlan plan = paymentPlanRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Payment plan not found: " + id));
        if (plan.isDeleted()) {
            throw new RecordNotFoundException("Payment plan not found: " + id);
        }
        return plan;
    }

    private void recordAction(PaymentPlan plan, String action, String notes) {
        PaymentPlanAction entry = new PaymentPlanAction();
        entry.setPlan(plan);
        entry.setActionDate(LocalDate.now());
        entry.setAction(action);
        entry.setNotes(trimToNull(notes));
        entry.setActive(true);
        entry.setDeleted(false);
        actionRepository.save(entry);
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new InvalidRequestException(message);
        }
        return value.trim();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private BigDecimal nonNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
