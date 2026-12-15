package com.edupack.paymentplan.services.serviceImpl;

import com.edupack.paymentplan.Model.PaymentPlanInstallment;

import java.math.BigDecimal;
import java.util.List;

final class InstallmentAllocator {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_PARTIAL = "PARTIAL";
    private static final String STATUS_PAID = "PAID";

    private InstallmentAllocator() {
    }

    static void allocate(List<PaymentPlanInstallment> installments, BigDecimal totalPaid) {
        BigDecimal remaining = totalPaid == null ? BigDecimal.ZERO : totalPaid;
        for (PaymentPlanInstallment installment : installments) {
            BigDecimal due = installment.getAmountDue() == null ? BigDecimal.ZERO : installment.getAmountDue();
            BigDecimal applied = remaining.min(due);
            if (applied.signum() < 0) {
                applied = BigDecimal.ZERO;
            }
            installment.setAmountPaid(applied);
            if (due.signum() == 0 || applied.compareTo(due) >= 0) {
                installment.setStatus(STATUS_PAID);
            } else if (applied.signum() > 0) {
                installment.setStatus(STATUS_PARTIAL);
            } else {
                installment.setStatus(STATUS_PENDING);
            }
            remaining = remaining.subtract(applied);
        }
    }
}
