package com.edupack.paymentplan.services;

import com.edupack.paymentplan.Model.PaymentPlanPayment;
import com.edupack.paymentplan.Model.PaymentPlanReversal;
import com.edupack.paymentplan.services.commands.PayCommand;

import java.util.List;

public interface PaymentService {

    PaymentPlanPayment pay(Long planId, PayCommand command);

    PaymentPlanReversal reverse(Long paymentId, String approvedBy, String reason);

    List<PaymentPlanPayment> listPayments(Long planId);
}
