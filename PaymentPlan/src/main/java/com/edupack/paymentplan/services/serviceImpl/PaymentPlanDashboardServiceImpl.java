package com.edupack.paymentplan.services.serviceImpl;

import com.edupack.paymentplan.Repositories.InstallmentRepository;
import com.edupack.paymentplan.Repositories.PaymentPlanRepository;
import com.edupack.paymentplan.Repositories.PaymentRepository;
import com.edupack.paymentplan.services.PaymentPlanDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentPlanDashboardServiceImpl implements PaymentPlanDashboardService {

    private static final String PAYMENT_STATUS_ACTIVE = "ACTIVE";
    private static final List<String> PLAN_STATUSES =
            List.of("PENDING", "POSTED", "COMPLETED", "DECLINED");

    private final PaymentPlanRepository paymentPlanRepository;
    private final PaymentRepository paymentRepository;
    private final InstallmentRepository installmentRepository;

    @Override
    public PaymentPlanDashboard dashboard() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String status : PLAN_STATUSES) {
            counts.put(status, paymentPlanRepository.countByPlanStatus(status));
        }

        BigDecimal totalDebt = nonNull(paymentPlanRepository.sumDebt());
        BigDecimal totalCollected = nonNull(paymentRepository.sumAmountByStatus(PAYMENT_STATUS_ACTIVE));
        BigDecimal outstanding = totalDebt.subtract(totalCollected);

        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());
        BigDecimal monthlyExpected = nonNull(
                installmentRepository.sumAmountDueBetween(monthStart, monthEnd));
        BigDecimal monthlyCollected = nonNull(
                installmentRepository.sumAmountPaidBetween(monthStart, monthEnd));

        return new PaymentPlanDashboard(
                counts,
                totalDebt,
                totalCollected,
                outstanding,
                monthlyExpected,
                monthlyCollected);
    }

    private BigDecimal nonNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
