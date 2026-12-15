package com.edupack.paymentplan.services;

import com.edupack.paymentplan.Model.PaymentPlan;
import com.edupack.paymentplan.Model.PaymentPlanAction;
import com.edupack.paymentplan.Model.PaymentPlanInstallment;
import com.edupack.paymentplan.Model.PaymentPlanPayment;
import com.edupack.paymentplan.services.commands.CreatePlanCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PlanService {

    PaymentPlan create(CreatePlanCommand command);

    Page<PaymentPlan> list(Pageable pageable, String status, String search);

    PaymentPlan get(Long id);

    PlanPreview preview(Long id);

    PaymentPlan approve(Long id);

    PaymentPlan decline(Long id);

    PaymentPlan editPeriod(Long id, Integer newPeriod);

    record PlanPreview(
            PaymentPlan plan,
            List<PaymentPlanInstallment> installments,
            List<PaymentPlanPayment> payments,
            List<PaymentPlanAction> actions) {
    }
}
