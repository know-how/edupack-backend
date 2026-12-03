package com.edupack.billing.services;

import com.edupack.billing.Model.Invoice;
import com.edupack.billing.Model.InvoiceLine;
import com.edupack.billing.services.commands.CreateInvoiceCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InvoiceService {

    /** Creates a DRAFT invoice with lines, computing totals. */
    Invoice create(CreateInvoiceCommand command);

    /**
     * Issues a DRAFT invoice: posts its balanced journal (DR Accounts Receivable,
     * CR revenue per line) through PostingService, then marks it ISSUED.
     * Idempotency is guarded by the V2 partial unique index
     * {@code uk_journal_source_posted} + the PostingService source check.
     */
    Invoice issue(Long id, Long issuedBy);

    Invoice findById(Long id);

    Page<Invoice> findAll(Pageable pageable);

    List<InvoiceLine> findLines(Long invoiceId);

    void softDelete(Long id);
}
