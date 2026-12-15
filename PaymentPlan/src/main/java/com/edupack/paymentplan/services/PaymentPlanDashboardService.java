package com.edupack.paymentplan.services;

import java.math.BigDecimal;
import java.util.Map;

public interface PaymentPlanDashboardService {

    PaymentPlanDashboard dashboard();

    record PaymentPlanDashboard(
            Map<String, Long> countsByStatus,
            BigDecimal totalDebt,
            BigDecimal totalCollected,
            BigDecimal outstanding,
            BigDecimal monthlyExpected,
            BigDecimal monthlyCollected) {
    }
}
