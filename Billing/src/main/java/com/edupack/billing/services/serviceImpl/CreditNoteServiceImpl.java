package com.edupack.billing.services.serviceImpl;

import com.edupack.billing.Model.CreditNote;
import com.edupack.billing.Model.Invoice;
import com.edupack.billing.Model.StudentAccount;
import com.edupack.billing.Repositories.CreditNoteRepository;
import com.edupack.billing.Repositories.InvoiceRepository;
import com.edupack.billing.Repositories.StudentAccountRepository;
import com.edupack.billing.services.CreditNoteService;
import com.edupack.billing.services.commands.CreateCreditNoteCommand;
import com.edupack.financialcore.Repositories.FiscalYearRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@AllArgsConstructor
public class CreditNoteServiceImpl implements CreditNoteService {

    private final CreditNoteRepository repository;
    private final StudentAccountRepository studentAccountRepository;
    private final InvoiceRepository invoiceRepository;
    private final FiscalYearRepository fiscalYearRepository;
    private final BillingJournalPoster journalPoster;

    @Override
    @Transactional
    public CreditNote create(CreateCreditNoteCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Credit note payload is required");
        }
        if (command.getStudentAccountId() == null) {
            throw new InvalidRequestException("Student account is required");
        }
        if (command.getTotalAmount() == null || command.getTotalAmount().signum() <= 0) {
            throw new InvalidRequestException("Credit note amount must be greater than zero");
        }
        if (isBlank(command.getReason())) {
            throw new InvalidRequestException("Credit note reason is required");
        }
        StudentAccount account = studentAccountRepository.findById(command.getStudentAccountId())
                .orElseThrow(() -> new RecordNotFoundException("Student account not found: " + command.getStudentAccountId()));

        CreditNote note = new CreditNote();
        note.setCreditNoteNumber(generateNoteNumber());
        note.setStudentAccount(account);
        note.setInvoice(resolveInvoice(command.getInvoiceId()));
        note.setReason(command.getReason());
        note.setNoteDate(command.getNoteDate() == null ? LocalDate.now() : command.getNoteDate());
        note.setCurrency(command.getCurrency() == null ? account.getCurrency() : command.getCurrency());
        note.setTotalAmount(command.getTotalAmount());
        note.setApprovedBy(command.getApprovedBy());
        note.setStatus("DRAFT");
        return repository.save(note);
    }

    @Override
    @Transactional
    public CreditNote approve(Long id, Long approvedBy) {
        CreditNote note = findById(id);
        if (!"DRAFT".equals(note.getStatus())) {
            throw new InvalidRequestException("Only DRAFT credit notes can be approved (status: " + note.getStatus() + ")");
        }
        note.setStatus("APPROVED");
        note.setApprovedBy(approvedBy);
        return repository.save(note);
    }

    @Override
    @Transactional
    public CreditNote post(Long id) {
        CreditNote note = findById(id);
        if (!"APPROVED".equals(note.getStatus())) {
            throw new InvalidRequestException("Only APPROVED credit notes can be posted (status: " + note.getStatus() + ")");
        }
        Long fiscalYearId = note.getInvoice() != null
                ? note.getInvoice().getFiscalYearId()
                : resolveOpenFiscalYearId();
        var journal = journalPoster.postCreditNote(
                note.getStudentAccount().getId(),
                note.getCreditNoteNumber(),
                note.getNoteDate(),
                note.getTotalAmount(),
                note.getId(),
                fiscalYearId);
        note.setJournalEntryId(journal.getId());
        note.setJournalEntry(journal);
        note.setStatus("POSTED");
        if (note.getInvoice() != null) {
            applyCreditToInvoice(note.getInvoice(), note.getTotalAmount());
        }
        return repository.save(note);
    }

    @Override
    @Transactional(readOnly = true)
    public CreditNote findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Credit note not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CreditNote> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        CreditNote note = findById(id);
        if ("POSTED".equals(note.getStatus())) {
            throw new InvalidRequestException("Posted credit notes cannot be deleted");
        }
        note.setDeleted(true);
        note.setActive(false);
        repository.save(note);
    }

    private void applyCreditToInvoice(Invoice invoice, BigDecimal amount) {
        invoice.setTotalCredited(invoice.getTotalCredited().add(amount));
        BigDecimal outstanding = invoice.getTotalAmount().subtract(invoice.getTotalPaid()).subtract(invoice.getTotalCredited());
        if (outstanding.signum() <= 0) {
            invoice.setStatus("CREDITED");
        }
        invoiceRepository.save(invoice);
    }

    private Invoice resolveInvoice(Long invoiceId) {
        if (invoiceId == null) {
            return null;
        }
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RecordNotFoundException("Invoice not found: " + invoiceId));
    }

    private Long resolveOpenFiscalYearId() {
        return fiscalYearRepository.findFirstByStatus("OPEN")
                .map(fy -> fy.getId())
                .orElseThrow(() -> new InvalidRequestException("No OPEN fiscal year found — cannot post credit note"));
    }

    private String generateNoteNumber() {
        String stamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long next = repository.count() + 1;
        return "CN-" + stamp + "-" + String.format("%05d", next);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
