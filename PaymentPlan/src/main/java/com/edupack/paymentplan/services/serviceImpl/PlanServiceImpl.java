package com.edupack.paymentplan.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.paymentplan.Model.PaymentPlan;
import com.edupack.paymentplan.Model.PaymentPlanAction;
import com.edupack.paymentplan.Model.PaymentPlanConfig;
import com.edupack.paymentplan.Model.PaymentPlanInstallment;
import com.edupack.paymentplan.Model.PaymentPlanPayment;
import com.edupack.paymentplan.Model.PaymentPlanTariff;
import com.edupack.paymentplan.Repositories.ActionRepository;
import com.edupack.paymentplan.Repositories.ConfigRepository;
import com.edupack.paymentplan.Repositories.InstallmentRepository;
import com.edupack.paymentplan.Repositories.PaymentPlanRepository;
import com.edupack.paymentplan.Repositories.PaymentRepository;
import com.edupack.paymentplan.Repositories.TariffRepository;
import com.edupack.paymentplan.services.PlanService;
import com.edupack.paymentplan.services.commands.CreatePlanCommand;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class PlanServiceImpl implements PlanService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_POSTED = "POSTED";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String STATUS_DECLINED = "DECLINED";
    private static final String PAYMENT_STATUS_ACTIVE = "ACTIVE";
    private static final List<String> ACTIVE_PLAN_STATUSES = List.of(STATUS_PENDING, STATUS_POSTED);
    private static final int DEFAULT_NUMBER_OF_PLANS = 1;
    private static final int MAX_PLAN_NUMBER_ATTEMPTS = 1000;

    private final PaymentPlanRepository paymentPlanRepository;
    private final InstallmentRepository installmentRepository;
    private final PaymentRepository paymentRepository;
    private final ActionRepository actionRepository;
    private final TariffRepository tariffRepository;
    private final ConfigRepository configRepository;

    @Override
    public PaymentPlan create(CreatePlanCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Payment plan payload is required");
        }
        String accountNumber = requireText(command.accountNumber(), "Account number is required");
        BigDecimal debt = command.debt();
        if (debt == null || debt.signum() <= 0) {
            throw new InvalidRequestException("Debt must be greater than zero");
        }
        Integer repaymentPeriod = command.repaymentPeriod();
        if (repaymentPeriod == null || repaymentPeriod <= 0) {
            throw new InvalidRequestException("Repayment period must be greater than zero");
        }
        LocalDate startDate = command.startDate() == null ? LocalDate.now() : command.startDate();
        BigDecimal deposit = command.deposit() == null ? BigDecimal.ZERO : command.deposit();
        if (deposit.signum() < 0) {
            throw new InvalidRequestException("Deposit must not be negative");
        }
        if (deposit.compareTo(debt) > 0) {
            throw new InvalidRequestException("Deposit must not exceed the debt");
        }
        String tariffCode = requireText(command.tariffCode(), "Tariff code is required");
        PaymentPlanTariff tariff = tariffRepository.findByTariffCodeIgnoreCase(tariffCode)
                .orElseThrow(() -> new RecordNotFoundException(
                        "Payment plan tariff not found: " + tariffCode));

        int allowedPlans = resolveNumberOfPlans();
        long activePlans = paymentPlanRepository.countByAccountNumberAndPlanStatusIn(
                accountNumber, ACTIVE_PLAN_STATUSES);
        if (activePlans >= allowedPlans) {
            throw new InvalidRequestException("Account " + accountNumber
                    + " already has the maximum of " + allowedPlans + " active payment plans");
        }

        PaymentPlan plan = new PaymentPlan();
        plan.setPlanNumber(nextPlanNumber(startDate.getYear()));
        plan.setAccountNumber(accountNumber);
        plan.setCustomerName(trimToNull(command.customerName()));
        plan.setTariffCode(tariff.getTariffCode());
        plan.setDebt(debt);
        plan.setRepaymentPeriod(repaymentPeriod);
        plan.setStartDate(startDate);
        plan.setEndDate(startDate.plusMonths(repaymentPeriod - 1L));
        plan.setDeposit(deposit);
        plan.setCredit(BigDecimal.ZERO);
        plan.setPlanStatus(STATUS_PENDING);
        if (tariff.getMaxPeriod() != null && repaymentPeriod > tariff.getMaxPeriod()) {
            plan.setPlanStatus(STATUS_POSTED);
        }
        plan.setActive(true);
        plan.setDeleted(false);
        plan = paymentPlanRepository.save(plan);

        List<PaymentPlanInstallment> installments = buildInstallments(
                plan, startDate, repaymentPeriod, debt.subtract(deposit));
        installmentRepository.saveAll(installments);

        if (deposit.signum() > 0) {
            PaymentPlanPayment depositPayment = new PaymentPlanPayment();
            depositPayment.setPlan(plan);
            depositPayment.setAccountNumber(accountNumber);
            depositPayment.setDatePaid(startDate);
            depositPayment.setAmount(deposit);
            depositPayment.setPurpose("Deposit");
            depositPayment.setReceiptNumber("DEP-" + plan.getPlanNumber());
            depositPayment.setStatus(PAYMENT_STATUS_ACTIVE);
            depositPayment.setActive(true);
            depositPayment.setDeleted(false);
            paymentRepository.save(depositPayment);
            plan.setCredit(deposit);
            plan = paymentPlanRepository.save(plan);
        }

        recordAction(plan, "Created", null);
        return plan;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentPlan> list(Pageable pageable, String status, String search) {
        Specification<PaymentPlan> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            if (StringUtils.hasText(status)) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.upper(root.get("planStatus")),
                        status.trim().toUpperCase(Locale.ROOT)));
            }
            if (StringUtils.hasText(search)) {
                String like = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("planNumber")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("accountNumber")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("customerName")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("tariffCode")), like)));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return paymentPlanRepository.findAll(specification, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentPlan get(Long id) {
        return requirePlan(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PlanPreview preview(Long id) {
        PaymentPlan plan = requirePlan(id);
        return new PlanPreview(
                plan,
                installmentRepository.findByPlanIdOrderByInstallmentNumberAsc(id),
                paymentRepository.findByPlanIdOrderByDatePaidAsc(id),
                actionRepository.findByPlanIdOrderByIdDesc(id));
    }

    @Override
    public PaymentPlan approve(Long id) {
        PaymentPlan plan = requirePlan(id);
        if (!STATUS_POSTED.equals(plan.getPlanStatus())) {
            throw new InvalidRequestException("Payment plan " + id + " is not POSTED (status: "
                    + plan.getPlanStatus() + ")");
        }
        plan.setPlanStatus(STATUS_PENDING);
        paymentPlanRepository.save(plan);
        recordAction(plan, "Approved", null);
        return plan;
    }

    @Override
    public PaymentPlan decline(Long id) {
        PaymentPlan plan = requirePlan(id);
        if (!STATUS_POSTED.equals(plan.getPlanStatus())) {
            throw new InvalidRequestException("Payment plan " + id + " is not POSTED (status: "
                    + plan.getPlanStatus() + ")");
        }
        plan.setPlanStatus(STATUS_DECLINED);
        paymentPlanRepository.save(plan);
        recordAction(plan, "Declined", null);
        return plan;
    }

    @Override
    public PaymentPlan editPeriod(Long id, Integer newPeriod) {
        PaymentPlan plan = requirePlan(id);
        if (!STATUS_POSTED.equals(plan.getPlanStatus()) && !STATUS_PENDING.equals(plan.getPlanStatus())) {
            throw new InvalidRequestException("Only POSTED or PENDING plans can be edited (status: "
                    + plan.getPlanStatus() + ")");
        }
        if (newPeriod == null || newPeriod <= 0) {
            throw new InvalidRequestException("New repayment period must be greater than zero");
        }
        Integer previousPeriod = plan.getRepaymentPeriod();
        LocalDate startDate = plan.getStartDate() == null ? LocalDate.now() : plan.getStartDate();
        BigDecimal net = nonNull(plan.getDebt()).subtract(nonNull(plan.getDeposit()));
        BigDecimal totalPaid = nonNull(paymentRepository.sumAmountByPlanIdAndStatus(
                plan.getId(), PAYMENT_STATUS_ACTIVE));

        installmentRepository.deleteByPlanId(plan.getId());
        plan.setRepaymentPeriod(newPeriod);
        plan.setEndDate(startDate.plusMonths(newPeriod - 1L));
        paymentPlanRepository.save(plan);

        List<PaymentPlanInstallment> installments = buildInstallments(
                plan, startDate, newPeriod, net);
        InstallmentAllocator.allocate(installments, totalPaid);
        installmentRepository.saveAll(installments);

        recordAction(plan, "Period changed", "Repayment period changed from "
                + previousPeriod + " to " + newPeriod);
        return plan;
    }

    private List<PaymentPlanInstallment> buildInstallments(PaymentPlan plan,
                                                           LocalDate startDate,
                                                           int period,
                                                           BigDecimal net) {
        BigDecimal safeNet = nonNull(net);
        BigDecimal base = safeNet.divide(BigDecimal.valueOf(period), 2, RoundingMode.HALF_UP);
        BigDecimal allocated = BigDecimal.ZERO;
        List<PaymentPlanInstallment> installments = new ArrayList<>();
        for (int number = 1; number <= period; number++) {
            BigDecimal amount = number < period ? base : safeNet.subtract(allocated);
            allocated = allocated.add(amount);
            PaymentPlanInstallment installment = new PaymentPlanInstallment();
            installment.setPlan(plan);
            installment.setInstallmentNumber(number);
            installment.setDueDate(startDate.plusMonths(number - 1L));
            installment.setAmountDue(amount);
            installment.setAmountPaid(BigDecimal.ZERO);
            installment.setStatus("PENDING");
            installment.setActive(true);
            installment.setDeleted(false);
            installments.add(installment);
        }
        return installments;
    }

    private String nextPlanNumber(int year) {
        String prefix = "PP-" + year + "-";
        long sequence = paymentPlanRepository.countByPlanNumberStartingWith(prefix) + 1;
        for (int attempt = 0; attempt < MAX_PLAN_NUMBER_ATTEMPTS; attempt++) {
            String candidate = prefix + sequence;
            if (paymentPlanRepository.findByPlanNumberIgnoreCase(candidate).isEmpty()) {
                return candidate;
            }
            sequence++;
        }
        throw new InvalidRequestException("Unable to allocate a unique payment plan number");
    }

    private int resolveNumberOfPlans() {
        return configRepository.findFirstByOrderByIdAsc()
                .map(PaymentPlanConfig::getNumberOfPlans)
                .filter(value -> value != null && value > 0)
                .orElse(DEFAULT_NUMBER_OF_PLANS);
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
