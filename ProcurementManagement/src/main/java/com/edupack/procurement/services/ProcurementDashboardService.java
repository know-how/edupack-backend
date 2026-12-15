package com.edupack.procurement.services;

import java.math.BigDecimal;
import java.util.Map;

public interface ProcurementDashboardService {

    record DashboardSummary(
            Map<String, Long> requisitionsByStatus,
            Map<String, Long> ordersByStatus,
            long supplierCount,
            BigDecimal budgetTotal) {
    }

    DashboardSummary summary();
}
