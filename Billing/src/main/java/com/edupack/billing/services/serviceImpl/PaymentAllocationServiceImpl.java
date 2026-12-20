package com.edupack.billing.services.serviceImpl;

import com.edupack.billing.Model.Invoice;
import com.edupack.billing.Model.PaymentAllocation;
import com.edupack.billing.Model.StudentAccount;
import com.edupack.billing.Repositories.InvoiceRepository;
import com.edupack.billing.Repositories.PaymentAllocationRepository;
import com.edupack.billing.Repositories.StudentAccountRepository;
import com.edupack.billing.services.PaymentAllocationService;
import com.edupack.billing.services.commands.CreatePaymentAllocationCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Repositories.FiscalYearRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@AllArgsConstructor
@Slf4j
public class PaymentAllocationServiceImpl implements PaymentAllocationService {

    private final PaymentAllocationRepository repository;
    private final StudentAccountRepository studentAccountRepository;
    private final InvoiceRepository invoiceRepository;
    private final FiscalYearRepository fiscalYearRepository;
    private final BillingJournalPoster journalPoster;

    @Override
    @Transactional
    public PaymentAllocation allocate(CreatePaymentAllocationCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Payment allocation payload is required");
        }
        if (command.getStudentAccountId() == null) {
            throw new InvalidRequestException("Student account is required");
        }
        if (command.getAmount() == null || command.getAmount().signum() <= 0) {
            throw new InvalidRequestException("Allocation amount must be greater than zero");
        }
        if (isBlank(command.getPaymentMethod())) {
            throw new InvalidRequestException("Payment method is required");
        }
        if (command.getSourceDocumentType() != null && command.getSourceDocumentId() != null
                && repository.existsBySourceDocumentTypeAndSourceDocumentId(
                        command.getSourceDocumentType(), command.getSourceDocumentId())) {
            throw new InvalidRequestException("Source payment already allocated: " + command.getSourceDocumentType()
                    + " #" + command.getSourceDocumentId());
        }

        StudentAccount account = studentAccountRepository.findById(command.getStudentAccountId())
                .orElseThrow(() -> new RecordNotFoundException("Student account not found: " + command.getStudentAccountId()));
        Invoice invoice = command.getInvoiceId() == null
                ? null
                : invoiceRepository.findById(command.getInvoiceId())
                        .orElseThrow(() -> new RecordNotFoundException("Invoice not found: " + command.getInvoiceId()));

        PaymentAllocation allocation = new PaymentAllocation();
        allocation.setAllocationNumber(generateAllocationNumber());
        allocation.setStudentAccount(account);
        allocation.setInvoice(invoice);
        allocation.setPaymentMethod(command.getPaymentMethod());
        allocation.setPaymentDate(command.getPaymentDate() == null ? LocalDate.now() : command.getPaymentDate());
        allocation.setCurrency(command.getCurrency() == null ? account.getCurrency() : command.getCurrency());
        allocation.setAmount(command.getAmount());
        allocation.setSourceDocumentType(command.getSourceDocumentType());
        allocation.setSourceDocumentId(command.getSourceDocumentId());
        allocation.setNotes(command.getNotes());
        allocation = repository.save(allocation);

        // Balanced journal (DR Bank, CR AR) via PostingService, linked to the
        // allocation as the source document (double-allocation guard).
        Long fiscalYearId = invoice != null
                ? invoice.getFiscalYearId()
                : resolveOpenFiscalYearId();
        var journal = journalPoster.postPaymentAllocation(
                account.getId(), allocation.getAllocationNumber(), allocation.getPaymentDate(),
                allocation.getAmount(), allocation.getId(), fiscalYearId);
        allocation.setJournalEntryId(journal.getId());
        allocation.setJournalEntry(journal);
        allocation = repository.save(allocation);

        if (invoice != null) {
            applyPaymentToInvoice(invoice, allocation.getAmount());
        }
        return allocation;
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentAllocation findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Payment allocation not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentAllocation> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        PaymentAllocation allocation = findById(id);
        allocation.setDeleted(true);
        allocation.setActive(false);
        repository.save(allocation);
    }

    private void applyPaymentToInvoice(Invoice invoice, BigDecimal amount) {
        invoice.setTotalPaid(invoice.getTotalPaid().add(amount));
        BigDecimal outstanding = invoice.getTotalAmount().subtract(invoice.getTotalPaid()).subtract(invoice.getTotalCredited());
        if (outstanding.signum() <= 0) {
            invoice.setStatus("PAID");
        } else if (invoice.getTotalPaid().signum() > 0) {
            invoice.setStatus("PARTIALLY_PAID");
        }
        invoiceRepository.save(invoice);
    }

    private Long resolveOpenFiscalYearId() {
        return fiscalYearRepository.findFirstByStatus("OPEN")
                .map(fy -> fy.getId())
                .orElseThrow(() -> new InvalidRequestException("No OPEN fiscal year found — cannot allocate payment"));
    }

    private String generateAllocationNumber() {
        String stamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long next = repository.count() + 1;
        return "PA-" + stamp + "-" + String.format("%05d", next);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
