package com.edupack.billing.services.serviceImpl;

import com.edupack.billing.Model.Invoice;
import com.edupack.billing.Model.InvoiceLine;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.financialcore.Model.JournalEntry;
import com.edupack.financialcore.Repositories.LedgerAccountRepository;
import com.edupack.financialcore.services.PostingService;
import com.edupack.financialcore.services.commands.PostJournalCommand;
import com.edupack.financialcore.services.commands.PostJournalLine;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared journal-building logic for the billing vertical slice.
 * All billing events post balanced journals through {@link PostingService},
 * which owns fiscal-year-open, balance, and source-uniqueness validation.
 *
 * Account-number conventions (seeded by Flyway V4):
 *   1100 Accounts Receivable (DEBIT) | 1200 Bank (DEBIT)
 *   revenue accounts per fee type: TUITION->4100, HOSTEL->4200, REGISTRATION->4300.
 */
@Component
@AllArgsConstructor
public class BillingJournalPoster {

    public static final String AR_ACCOUNT_NUMBER = "1100";
    public static final String BANK_ACCOUNT_NUMBER = "1200";

    private final PostingService postingService;
    private final LedgerAccountRepository ledgerAccountRepository;

    /**
     * Posts the invoice journal: DR AR for the total, CR revenue per line.
     * @return the POSTED journal entry (linked to INVOICE source).
     */
    public JournalEntry postInvoice(Invoice invoice, List<InvoiceLine> lines) {
        Long fiscalYearId = invoice.getFiscalYearId();
        PostJournalCommand command = new PostJournalCommand();
        command.setEntryNumber("GL-INV-" + invoice.getInvoiceNumber());
        command.setEntryDate(invoice.getInvoiceDate());
        command.setDescription("Invoice " + invoice.getInvoiceNumber() + " — student account "
                + invoice.getStudentAccount().getAccountNumber());
        command.setFiscalYearId(fiscalYearId);
        command.setSourceDocumentType("INVOICE");
        command.setSourceDocumentId(invoice.getId());

        List<PostJournalLine> legs = new ArrayList<>();
        legs.add(leg(AR_ACCOUNT_NUMBER, fiscalYearId, invoice.getTotalAmount(), BigDecimal.ZERO,
                "Invoice " + invoice.getInvoiceNumber() + " receivable", invoice.getCurrency()));
        for (InvoiceLine line : lines) {
            Long revenueAccountId = resolveRevenueAccount(line, fiscalYearId);
            legs.add(legByAccountId(revenueAccountId, fiscalYearId, BigDecimal.ZERO, line.getLineAmount(),
                    line.getDescription(), invoice.getCurrency()));
        }
        command.setLines(legs);
        return postingService.post(command);
    }

    /**
     * Posts a credit note: DR revenue, CR AR (reduces receivable).
     * @param sourceDocumentId the persisted credit-note id (journal source link).
     */
    public JournalEntry postCreditNote(Long studentAccountId, String noteNumber, LocalDate noteDate,
                                       BigDecimal amount, Long sourceDocumentId, Long fiscalYearId) {
        Long revenueAccountId = revenueAccountForType("TUITION", fiscalYearId);
        PostJournalCommand command = new PostJournalCommand();
        command.setEntryNumber("GL-CN-" + noteNumber);
        command.setEntryDate(noteDate);
        command.setDescription("Credit note " + noteNumber + " — student account " + studentAccountId);
        command.setFiscalYearId(fiscalYearId);
        command.setSourceDocumentType("CREDIT_NOTE");
        command.setSourceDocumentId(sourceDocumentId);
        command.setLines(List.of(
                legByAccountId(revenueAccountId, fiscalYearId, amount, BigDecimal.ZERO, "Credit note " + noteNumber),
                leg(AR_ACCOUNT_NUMBER, fiscalYearId, BigDecimal.ZERO, amount, "Credit note " + noteNumber + " receivable reduction")
        ));
        return postingService.post(command);
    }

    /**
     * Posts a debit note: DR AR, CR revenue (additional charge).
     * @param sourceDocumentId the persisted debit-note id (journal source link).
     */
    public JournalEntry postDebitNote(Long studentAccountId, String noteNumber, LocalDate noteDate,
                                      BigDecimal amount, Long sourceDocumentId, Long fiscalYearId) {
        Long revenueAccountId = revenueAccountForType("TUITION", fiscalYearId);
        PostJournalCommand command = new PostJournalCommand();
        command.setEntryNumber("GL-DN-" + noteNumber);
        command.setEntryDate(noteDate);
        command.setDescription("Debit note " + noteNumber + " — student account " + studentAccountId);
        command.setFiscalYearId(fiscalYearId);
        command.setSourceDocumentType("DEBIT_NOTE");
        command.setSourceDocumentId(sourceDocumentId);
        command.setLines(List.of(
                leg(AR_ACCOUNT_NUMBER, fiscalYearId, amount, BigDecimal.ZERO, "Debit note " + noteNumber + " charge"),
                legByAccountId(revenueAccountId, fiscalYearId, BigDecimal.ZERO, amount, "Debit note " + noteNumber)
        ));
        return postingService.post(command);
    }

    /**
     * Posts a payment allocation: DR Bank, CR AR.
     * @param sourceDocumentId the persisted allocation id (journal source link).
     */
    public JournalEntry postPaymentAllocation(Long studentAccountId, String allocationNumber, LocalDate paymentDate,
                                              BigDecimal amount, Long sourceDocumentId, Long fiscalYearId) {
        PostJournalCommand command = new PostJournalCommand();
        command.setEntryNumber("GL-PAY-" + allocationNumber);
        command.setEntryDate(paymentDate);
        command.setDescription("Payment allocation " + allocationNumber + " — student account " + studentAccountId);
        command.setFiscalYearId(fiscalYearId);
        command.setSourceDocumentType("PAYMENT_ALLOCATION");
        command.setSourceDocumentId(sourceDocumentId);
        command.setLines(List.of(
                leg(BANK_ACCOUNT_NUMBER, fiscalYearId, amount, BigDecimal.ZERO, "Payment allocation " + allocationNumber),
                leg(AR_ACCOUNT_NUMBER, fiscalYearId, BigDecimal.ZERO, amount, "Payment allocation " + allocationNumber + " receivable reduction")
        ));
        return postingService.post(command);
    }

    // ---- helpers ------------------------------------------------------------

    private PostJournalLine leg(String accountNumber, Long fiscalYearId,
                                BigDecimal debit, BigDecimal credit, String narration) {
        return leg(accountNumber, fiscalYearId, debit, credit, narration, null);
    }

    private PostJournalLine leg(String accountNumber, Long fiscalYearId,
                                BigDecimal debit, BigDecimal credit, String narration, String currency) {
        Long accountId = ledgerAccountRepository.findByAccountNumberAndFiscalYearId(accountNumber, fiscalYearId)
                .map(a -> a.getId())
                .orElseThrow(() -> new InvalidRequestException("Ledger account " + accountNumber
                        + " not found for fiscal year " + fiscalYearId));
        return legByAccountId(accountId, fiscalYearId, debit, credit, narration, currency);
    }

    private PostJournalLine legByAccountId(Long accountId, Long fiscalYearId,
                                           BigDecimal debit, BigDecimal credit, String narration) {
        return legByAccountId(accountId, fiscalYearId, debit, credit, narration, null);
    }

    private PostJournalLine legByAccountId(Long accountId, Long fiscalYearId,
                                           BigDecimal debit, BigDecimal credit, String narration, String currency) {
        PostJournalLine leg = new PostJournalLine();
        leg.setLedgerAccountId(accountId);
        leg.setDebitAmount(debit);
        leg.setCreditAmount(credit);
        leg.setNarration(narration);
        leg.setCurrency(currency);
        return leg;
    }

    private Long resolveRevenueAccount(InvoiceLine line, Long fiscalYearId) {
        if (line.getGlRevenueAccountId() != null) {
            return line.getGlRevenueAccountId();
        }
        return revenueAccountForType(line.getLineType(), fiscalYearId);
    }

    private Long revenueAccountForType(String lineType, Long fiscalYearId) {
        String accountNumber;
        switch (lineType == null ? "OTHER" : lineType) {
            case "HOSTEL": accountNumber = "4200"; break;
            case "REGISTRATION": accountNumber = "4300"; break;
            default: accountNumber = "4100"; // TUITION, GRADUATION, LIBRARY, LAB, OTHER
        }
        return ledgerAccountRepository.findByAccountNumberAndFiscalYearId(accountNumber, fiscalYearId)
                .map(a -> a.getId())
                .orElseThrow(() -> new InvalidRequestException("Revenue ledger account " + accountNumber
                        + " not found for fiscal year " + fiscalYearId));
    }
}
