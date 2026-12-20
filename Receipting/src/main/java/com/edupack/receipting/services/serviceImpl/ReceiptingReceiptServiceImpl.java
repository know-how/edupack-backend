package com.edupack.receipting.services.serviceImpl;

import com.edupack.billing.Model.Invoice;
import com.edupack.billing.Model.PaymentAllocation;
import com.edupack.billing.Model.StudentAccount;
import com.edupack.billing.Repositories.InvoiceRepository;
import com.edupack.billing.Repositories.PaymentAllocationRepository;
import com.edupack.billing.Repositories.StudentAccountRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Repositories.LedgerAccountRepository;
import com.edupack.financialcore.services.PostingService;
import com.edupack.financialcore.services.commands.PostJournalCommand;
import com.edupack.financialcore.services.commands.PostJournalLine;
import com.edupack.receipting.Models.Receipt;
import com.edupack.receipting.Repositories.ReceiptRepository;
import com.edupack.receipting.services.ReceiptingReceiptService;
import com.edupack.receipting.services.commands.CaptureReceiptCommand;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class ReceiptingReceiptServiceImpl implements ReceiptingReceiptService {

    public static final String AR_ACCOUNT_NUMBER = "1100";
    public static final String BANK_ACCOUNT_NUMBER = "1200";

    /** Matches ck_receipt_method on the receipt table (V10). */
    private static final List<String> PAYMENT_METHODS = List.of(
            "CASH", "BANK_TRANSFER", "POS", "CARD", "ECOCASH", "ONEMONEY", "ZIPIT", "PAYNOW", "MUKURU", "OTHER");

    private final ReceiptRepository repository;
    private final StudentAccountRepository studentAccountRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentAllocationRepository paymentAllocationRepository;
    private final PostingService postingService;
    private final LedgerAccountRepository ledgerAccountRepository;

    @Override
    @Transactional
    public Receipt capture(CaptureReceiptCommand command) {
        // ---- basics ---------------------------------------------------------
        if (command == null) {
            throw new InvalidRequestException("Receipt payload is required");
        }
        if (command.getStudentAccountId() == null) {
            throw new InvalidRequestException("Student account is required");
        }
        if (command.getTotalAmount() == null || command.getTotalAmount().signum() <= 0) {
            throw new InvalidRequestException("Receipt amount must be greater than zero");
        }
        if (isBlank(command.getPaymentMethod())) {
            throw new InvalidRequestException("Payment method is required");
        }
        if (!PAYMENT_METHODS.contains(command.getPaymentMethod())) {
            throw new InvalidRequestException("Payment method " + command.getPaymentMethod()
                    + " is not supported. Allowed: " + String.join(", ", PAYMENT_METHODS));
        }

        StudentAccount account = studentAccountRepository.findById(command.getStudentAccountId())
                .orElseThrow(() -> new RecordNotFoundException("Student account not found: " + command.getStudentAccountId()));
        if (!account.isActive() || account.isDeleted()) {
            throw new InvalidRequestException("Student account " + account.getAccountNumber() + " is not active");
        }

        // ---- resolve invoice allocations ------------------------------------
        List<AllocationTarget> targets = resolveAllocations(account, command);
        BigDecimal allocatedTotal = targets.stream()
                .map(AllocationTarget::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (allocatedTotal.compareTo(command.getTotalAmount()) != 0) {
            throw new InvalidRequestException("Allocation total " + allocatedTotal.toPlainString()
                    + " does not match receipt amount " + command.getTotalAmount().toPlainString());
        }

        // ---- create the receipt (GENERATED) ---------------------------------
        Receipt receipt = new Receipt();
        receipt.setReceiptNumber(generateReceiptNumber());
        receipt.setStudentAccountId(account.getId());
        receipt.setStudentAccount(account);
        receipt.setPayerName(command.getPayerName());
        receipt.setReceiptDate(command.getReceiptDate() == null ? LocalDate.now() : command.getReceiptDate());
        receipt.setCurrency(command.getCurrency() == null ? account.getCurrency() : command.getCurrency());
        receipt.setTotalAmount(command.getTotalAmount());
        receipt.setPaymentMethod(command.getPaymentMethod());
        receipt.setPaymentReference(command.getPaymentReference());
        receipt.setBankDepositAccount(command.getBankDepositAccount());
        receipt.setRemarks(command.getRemarks());
        receipt.setStatus("GENERATED");
        receipt = repository.save(receipt);

        // ---- post ONE balanced journal (DR Bank, CR AR) ----------------------
        Long fiscalYearId = targets.get(0).invoice().getFiscalYearId();
        PostJournalCommand journal = new PostJournalCommand();
        journal.setEntryNumber("GL-RCPT-" + receipt.getReceiptNumber());
        journal.setEntryDate(receipt.getReceiptDate());
        journal.setDescription("Receipt " + receipt.getReceiptNumber() + " — student account " + account.getAccountNumber());
        journal.setFiscalYearId(fiscalYearId);
        journal.setSourceDocumentType("RECEIPT");
        journal.setSourceDocumentId(receipt.getId());
        journal.setLines(List.of(
                leg(BANK_ACCOUNT_NUMBER, fiscalYearId, command.getTotalAmount(), BigDecimal.ZERO,
                        "Receipt " + receipt.getReceiptNumber() + " cash/bank", receipt.getCurrency()),
                leg(AR_ACCOUNT_NUMBER, fiscalYearId, BigDecimal.ZERO, command.getTotalAmount(),
                        "Receipt " + receipt.getReceiptNumber() + " receivable reduction", receipt.getCurrency())
        ));
        var postedJournal = postingService.post(journal);

        // ---- allocations + invoice application -------------------------------
        for (AllocationTarget target : targets) {
            PaymentAllocation allocation = new PaymentAllocation();
            allocation.setAllocationNumber(generateAllocationNumber());
            allocation.setStudentAccount(account);
            allocation.setInvoice(target.invoice());
            allocation.setPaymentMethod(command.getPaymentMethod());
            allocation.setPaymentDate(receipt.getReceiptDate());
            allocation.setCurrency(receipt.getCurrency());
            allocation.setAmount(target.amount());
            allocation.setSourceDocumentType("RECEIPT");
            allocation.setSourceDocumentId(receipt.getId());
            allocation.setJournalEntryId(postedJournal.getId());
            allocation.setJournalEntry(postedJournal);
            allocation.setReceiptId(receipt.getId());
            allocation.setNotes(command.getRemarks());
            paymentAllocationRepository.save(allocation);

            applyToInvoice(target.invoice(), target.amount());
        }

        // ---- mark POSTED -----------------------------------------------------
        receipt.setJournalEntryId(postedJournal.getId());
        receipt.setJournalEntry(postedJournal);
        receipt.setStatus("POSTED");
        return repository.save(receipt);
    }

    @Override
    @Transactional(readOnly = true)
    public Receipt findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Receipt not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Receipt> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentAllocation> findAllocations(Long receiptId) {
        return paymentAllocationRepository.findByReceiptId(receiptId);
    }

    @Override
    @Transactional
    public Receipt cancel(Long id) {
        Receipt receipt = findById(id);
        if ("POSTED".equals(receipt.getStatus())) {
            throw new InvalidRequestException("Posted receipts cannot be cancelled — reverse via a refund/credit workflow");
        }
        receipt.setStatus("CANCELLED");
        receipt.setActive(false);
        return repository.save(receipt);
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        Receipt receipt = findById(id);
        receipt.setDeleted(true);
        receipt.setActive(false);
        repository.save(receipt);
    }

    // ---- allocation resolution ----------------------------------------------

    private List<AllocationTarget> resolveAllocations(StudentAccount account, CaptureReceiptCommand command) {
        List<AllocationTarget> targets = new ArrayList<>();
        if (command.getAllocations() != null && !command.getAllocations().isEmpty()) {
            for (CaptureReceiptCommand.AllocationLine line : command.getAllocations()) {
                if (line.getInvoiceId() == null || line.getAmount() == null || line.getAmount().signum() <= 0) {
                    throw new InvalidRequestException("Every allocation requires an invoice and a positive amount");
                }
                Invoice invoice = requireAllocatable(account, line.getInvoiceId());
                if (line.getAmount().compareTo(outstanding(invoice)) > 0) {
                    throw new InvalidRequestException("Allocation " + line.getAmount().toPlainString()
                            + " exceeds the outstanding balance " + outstanding(invoice).toPlainString()
                            + " of invoice " + invoice.getInvoiceNumber());
                }
                targets.add(new AllocationTarget(invoice, line.getAmount()));
            }
        } else if (command.getInvoiceId() != null) {
            Invoice invoice = requireAllocatable(account, command.getInvoiceId());
            if (command.getTotalAmount().compareTo(outstanding(invoice)) > 0) {
                throw new InvalidRequestException("Receipt amount " + command.getTotalAmount().toPlainString()
                        + " exceeds the outstanding balance " + outstanding(invoice).toPlainString()
                        + " of invoice " + invoice.getInvoiceNumber());
            }
            targets.add(new AllocationTarget(invoice, command.getTotalAmount()));
        } else {
            // Waterfall: oldest outstanding invoice first, consuming the receipt
            // total across invoices until it is fully allocated.
            BigDecimal remaining = command.getTotalAmount();
            List<Invoice> outstanding = invoiceRepository.findByStudentAccountId(account.getId()).stream()
                    .filter(inv -> inv.isActive() && !inv.isDeleted())
                    // Only ISSUED / PARTIALLY_PAID invoices are receivable; DRAFT,
                    // VOID and CREDITED invoices cannot be allocated a payment.
                    .filter(inv -> "ISSUED".equals(inv.getStatus()) || "PARTIALLY_PAID".equals(inv.getStatus()))
                    .filter(inv -> outstanding(inv).signum() > 0)
                    .sorted(Comparator.comparing(Invoice::getDueDate))
                    .toList();
            for (Invoice inv : outstanding) {
                BigDecimal allocate = outstanding(inv).min(remaining);
                targets.add(new AllocationTarget(inv, allocate));
                remaining = remaining.subtract(allocate);
                if (remaining.signum() <= 0) {
                    break;
                }
            }
            if (targets.isEmpty()) {
                throw new InvalidRequestException("Student account " + account.getAccountNumber()
                        + " has no outstanding invoices to allocate the payment to");
            }
        }
        if (targets.isEmpty()) {
            throw new InvalidRequestException("No invoice allocation could be resolved for the payment");
        }
        return targets;
    }

    private Invoice requireAllocatable(StudentAccount account, Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RecordNotFoundException("Invoice not found: " + invoiceId));
        if (!invoice.getStudentAccount().getId().equals(account.getId())) {
            throw new InvalidRequestException("Invoice " + invoice.getInvoiceNumber()
                    + " does not belong to student account " + account.getAccountNumber());
        }
        if (!"ISSUED".equals(invoice.getStatus()) && !"PARTIALLY_PAID".equals(invoice.getStatus())) {
            throw new InvalidRequestException("Invoice " + invoice.getInvoiceNumber()
                    + " is not receivable (status: " + invoice.getStatus() + ")");
        }
        return invoice;
    }

    private BigDecimal outstanding(Invoice invoice) {
        return invoice.getTotalAmount()
                .subtract(invoice.getTotalPaid())
                .subtract(invoice.getTotalCredited());
    }

    private void applyToInvoice(Invoice invoice, BigDecimal amount) {
        invoice.setTotalPaid(invoice.getTotalPaid().add(amount));
        BigDecimal remaining = outstanding(invoice);
        if (remaining.signum() <= 0) {
            invoice.setStatus("PAID");
        } else if (invoice.getTotalPaid().signum() > 0) {
            invoice.setStatus("PARTIALLY_PAID");
        }
        invoiceRepository.save(invoice);
    }

    // ---- journal helpers -----------------------------------------------------

    private PostJournalLine leg(String accountNumber, Long fiscalYearId,
                                BigDecimal debit, BigDecimal credit, String narration, String currency) {
        Long accountId = ledgerAccountRepository.findByAccountNumberAndFiscalYearId(accountNumber, fiscalYearId)
                .map(a -> a.getId())
                .orElseThrow(() -> new InvalidRequestException("Ledger account " + accountNumber
                        + " not found for fiscal year " + fiscalYearId));
        PostJournalLine leg = new PostJournalLine();
        leg.setLedgerAccountId(accountId);
        leg.setDebitAmount(debit);
        leg.setCreditAmount(credit);
        leg.setNarration(narration);
        leg.setCurrency(currency);
        return leg;
    }

    // ---- number generation ---------------------------------------------------

    private String generateReceiptNumber() {
        String stamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long next = repository.count() + 1;
        return "RCPT-" + stamp + "-" + String.format("%05d", next);
    }

    private String generateAllocationNumber() {
        String stamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long next = paymentAllocationRepository.count() + 1;
        return "PA-" + stamp + "-" + String.format("%05d", next);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private record AllocationTarget(Invoice invoice, BigDecimal amount) {
    }
}
