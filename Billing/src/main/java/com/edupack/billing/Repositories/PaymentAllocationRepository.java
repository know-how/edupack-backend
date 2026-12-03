package com.edupack.billing.Repositories;

import com.edupack.billing.Model.PaymentAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentAllocationRepository extends JpaRepository<PaymentAllocation, Long> {

    Optional<PaymentAllocation> findByAllocationNumber(String allocationNumber);

    List<PaymentAllocation> findByInvoiceId(Long invoiceId);

    List<PaymentAllocation> findByReceiptId(Long receiptId);

    boolean existsBySourceDocumentTypeAndSourceDocumentId(String sourceDocumentType, Long sourceDocumentId);

    long countByPaymentMethod(String paymentMethod);
}
