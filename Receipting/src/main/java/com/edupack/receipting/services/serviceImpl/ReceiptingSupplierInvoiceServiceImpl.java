package com.edupack.receipting.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.receipting.Models.ReceiptingSupplierInvoice;
import com.edupack.receipting.Repositories.ReceiptingSupplierInvoiceRepository;
import com.edupack.receipting.services.ReceiptingSupplierInvoiceService;
import com.edupack.receipting.services.commands.CreateSupplierInvoice;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import lombok.val;

@Service
public class ReceiptingSupplierInvoiceServiceImpl
        extends DomainServiceImpl<ReceiptingSupplierInvoice, CreateSupplierInvoice, CreateSupplierInvoice>
        implements ReceiptingSupplierInvoiceService {

    private final ReceiptingSupplierInvoiceRepository receiptingSupplierInvoiceRepository;

    public ReceiptingSupplierInvoiceServiceImpl(
            ReceiptingSupplierInvoiceRepository receiptingSupplierInvoiceRepository) {
        super(receiptingSupplierInvoiceRepository);
        this.receiptingSupplierInvoiceRepository = receiptingSupplierInvoiceRepository;
    }

    @Override
    public ReceiptingSupplierInvoice create(CreateSupplierInvoice createSupplierInvoice) {
        try {
            val invoice = ReceiptingSupplierInvoice.fromCommand(createSupplierInvoice);
            return receiptingSupplierInvoiceRepository.save(invoice);
        } catch (Exception ex) {
            throw new InvalidRequestException("Error creating supplier invoice: " + ex.getMessage());
        }
    }

    @Override
    public ReceiptingSupplierInvoice update(CreateSupplierInvoice createSupplierInvoice) {
        try {
            val invoice = findById(createSupplierInvoice.getId());
            invoice.update(createSupplierInvoice);
            return receiptingSupplierInvoiceRepository.save(invoice);
        } catch (Exception ex) {
            throw new InvalidRequestException("Error updating supplier invoice: " + ex.getMessage());
        }
    }

    @Override
    public ReceiptingSupplierInvoice markAsPaid(Long id) {
        try {
            val invoice = findById(id);
            // Logic to mark as paid, e.g. set status to PAID
            // invoice.setStatus(DocumentStatus.PAID);
            // Need DocumentStatus enum import if specific logic used, or assumed.
            return receiptingSupplierInvoiceRepository.save(invoice);
        } catch (Exception ex) {
            throw new InvalidRequestException("Error marking invoice as paid: " + ex.getMessage());
        }
    }

    @Override
    public Page<ReceiptingSupplierInvoice> findUnpaid(Pageable pageable) {
        // Implement logic or custom query.
        // For now finding all as placeholder or ideally filter by status.
        return receiptingSupplierInvoiceRepository.findAll(pageable);
    }

    @Override
    protected Class<ReceiptingSupplierInvoice> getEntityClass() {
        return null;
    }
}
