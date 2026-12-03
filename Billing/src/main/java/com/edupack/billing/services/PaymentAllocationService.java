package com.edupack.billing.services;

import com.edupack.billing.Model.PaymentAllocation;
import com.edupack.billing.services.commands.CreatePaymentAllocationCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentAllocationService {

    /**
     * Creates and posts a payment allocation in one transaction:
     * journal (DR Bank, CR Accounts Receivable) via PostingService, then applies
     * the payment to the invoice's total_paid / status.
     */
    PaymentAllocation allocate(CreatePaymentAllocationCommand command);

    PaymentAllocation findById(Long id);

    Page<PaymentAllocation> findAll(Pageable pageable);

    void softDelete(Long id);
}
