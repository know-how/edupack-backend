package com.edupack.vouchermanagement.services;

import java.math.BigDecimal;
import java.util.Map;

public record VoucherDashboard(
        Map<String, Long> countsByStatus,
        long totalVouchers,
        BigDecimal totalPaid) {
}
