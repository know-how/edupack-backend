package com.edupack.billing.services.serviceImpl;

import com.edupack.billing.Model.DebitNote;
import com.edupack.billing.Model.Invoice;
import com.edupack.billing.Model.StudentAccount;
import com.edupack.billing.Repositories.DebitNoteRepository;
import com.edupack.billing.Repositories.InvoiceRepository;
import com.edupack.billing.Repositories.StudentAccountRepository;
import com.edupack.billing.services.DebitNoteService;
import com.edupack.billing.services.commands.CreateDebitNoteCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Repositories.FiscalYearRepository;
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
public class DebitNoteServiceImpl implements DebitNoteService {

    private final DebitNoteRepository repository;
    private final StudentAccountRepository studentAccountRepository;
    private final InvoiceRepository invoiceRepository;
    private final FiscalYearRepository fiscalYearRepository;
    private final BillingJournalPoster journalPoster;

    @Override
    @Transactional
    public DebitNote create(CreateDebitNoteCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Debit note payload is required");
        }
        if (command.getStudentAccountId() == null) {
            throw new InvalidRequestException("Student account is required");
        }
        if (command.getTotalAmount() == null || command.getTotalAmount().signum() <= 0) {
            throw new InvalidRequestException("Debit note amount must be greater than zero");
        }
        if (isBlank(command.getReason())) {
            throw new InvalidRequestException("Debit note reason is required");
        }
        StudentAccount account = studentAccountRepository.findById(command.getStudentAccountId())
                .orElseThrow(() -> new RecordNotFoundException("Student account not found: " + command.getStudentAccountId()));

        DebitNote note = new DebitNote();
        note.setDebitNoteNumber(generateNoteNumber());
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
    public DebitNote approve(Long id, Long approvedBy) {
        DebitNote note = findById(id);
        if (!"DRAFT".equals(note.getStatus())) {
            throw new InvalidRequestException("Only DRAFT debit notes can be approved (status: " + note.getStatus() + ")");
        }
        note.setStatus("APPROVED");
        note.setApprovedBy(approvedBy);
        return repository.save(note);
    }

    @Override
    @Transactional
    public DebitNote post(Long id) {
        DebitNote note = findById(id);
        if (!"APPROVED".equals(note.getStatus())) {
            throw new InvalidRequestException("Only APPROVED debit notes can be posted (status: " + note.getStatus() + ")");
        }
        Long fiscalYearId = note.getInvoice() != null
                ? note.getInvoice().getFiscalYearId()
                : resolveOpenFiscalYearId();
        var journal = journalPoster.postDebitNote(
                note.getStudentAccount().getId(),
                note.getDebitNoteNumber(),
                note.getNoteDate(),
                note.getTotalAmount(),
                note.getId(),
                fiscalYearId);
        note.setJournalEntryId(journal.getId());
        note.setJournalEntry(journal);
        note.setStatus("POSTED");
        if (note.getInvoice() != null) {
            applyDebitToInvoice(note.getInvoice(), note.getTotalAmount());
        }
        return repository.save(note);
    }

    @Override
    @Transactional(readOnly = true)
    public DebitNote findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Debit note not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DebitNote> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        DebitNote note = findById(id);
        if ("POSTED".equals(note.getStatus())) {
            throw new InvalidRequestException("Posted debit notes cannot be deleted");
        }
        note.setDeleted(true);
        note.setActive(false);
        repository.save(note);
    }

    private void applyDebitToInvoice(Invoice invoice, BigDecimal amount) {
        invoice.setTotalAmount(invoice.getTotalAmount().add(amount));
        invoice.setSubtotal(invoice.getSubtotal().add(amount));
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
                .orElseThrow(() -> new InvalidRequestException("No OPEN fiscal year found — cannot post debit note"));
    }

    private String generateNoteNumber() {
        String stamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long next = repository.count() + 1;
        return "DN-" + stamp + "-" + String.format("%05d", next);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
