package com.edupack.receipting.services;

import com.edupack.receipting.Models.ReceiptingSupplierInvoice;
import com.edupack.receipting.services.commands.CreateSupplierInvoice;
import com.edupack.commons.service.DomainService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReceiptingSupplierInvoiceService
        extends DomainService<ReceiptingSupplierInvoice, CreateSupplierInvoice, CreateSupplierInvoice> {
    ReceiptingSupplierInvoice markAsPaid(Long id);

    Page<ReceiptingSupplierInvoice> findUnpaid(Pageable pageable);
}
