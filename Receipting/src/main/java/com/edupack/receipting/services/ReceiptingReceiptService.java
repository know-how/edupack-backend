package com.edupack.receipting.services;

import com.edupack.billing.Model.PaymentAllocation;
import com.edupack.receipting.Models.Receipt;
import com.edupack.receipting.services.commands.CaptureReceiptCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ReceiptingReceiptService {

    /**
     * Captures a payment as a receipt: auto-generates the receipt number,
     * allocates the payment across the student's invoices, posts ONE balanced
     * journal (DR Bank, CR AR) through PostingService, links the allocations to
     * the receipt, and marks the receipt POSTED — all atomically.
     */
    Receipt capture(CaptureReceiptCommand command);

    Receipt findById(Long id);

    Page<Receipt> findAll(Pageable pageable);

    List<PaymentAllocation> findAllocations(Long receiptId);

    /** CANCELLED — only permitted before the receipt is POSTED. */
    Receipt cancel(Long id);

    void softDelete(Long id);
}
