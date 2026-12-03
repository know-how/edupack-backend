package com.edupack.billing.Repositories;

import com.edupack.billing.Model.InvoiceLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceLineRepository extends JpaRepository<InvoiceLine, Long> {

    List<InvoiceLine> findByInvoiceIdOrderByLineNumberAsc(Long invoiceId);

    void deleteByInvoiceId(Long invoiceId);
}
