package com.edupack.financialcore.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.CostCenter;
import com.edupack.financialcore.Model.FiscalPeriod;
import com.edupack.financialcore.Model.FiscalYear;
import com.edupack.financialcore.Model.JournalEntry;
import com.edupack.financialcore.Model.JournalEntryLine;
import com.edupack.financialcore.Model.LedgerAccount;
import com.edupack.financialcore.Repositories.CostCenterRepository;
import com.edupack.financialcore.Repositories.FiscalPeriodRepository;
import com.edupack.financialcore.Repositories.FiscalYearRepository;
import com.edupack.financialcore.Repositories.JournalEntryLineRepository;
import com.edupack.financialcore.Repositories.JournalEntryRepository;
import com.edupack.financialcore.Repositories.LedgerAccountRepository;
import com.edupack.financialcore.services.PostingService;
import com.edupack.financialcore.services.commands.PostJournalCommand;
import com.edupack.financialcore.services.commands.PostJournalLine;
import com.edupack.parameters.currency.context.exchange.CurrencyExchangeRateService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PostingService — the first real billing code on the V2/V3 schema.
 *
 * Guarantees (all within a single transaction):
 *  1. Balanced journal — total debits must equal total credits and be &gt; 0.
 *  2. Fiscal-year-open guard — the journal's fiscal year must exist and be OPEN.
 *  3. Source-document uniqueness — one POSTED journal per (source_document_type,
 *     source_document_id), enforced in code and backed by the DB partial unique
 *     index {@code uk_journal_source_posted} (defense in depth).
 *  4. One leg per line — each line is either a debit or a credit, never both/neither.
 *  5. Ledger balances updated atomically with the posting (DEBIT-normal accounts
 *     increase on debit, CREDIT-normal accounts increase on credit).
 */
@Service
@AllArgsConstructor
@Slf4j
public class PostingServiceImpl implements PostingService {

    public static final String STATUS_POSTED = "POSTED";
    public static final String STATUS_OPEN = "OPEN";
    public static final String NORMAL_DEBIT = "DEBIT";
    public static final String NORMAL_CREDIT = "CREDIT";

    private final FiscalYearRepository fiscalYearRepository;
    private final LedgerAccountRepository ledgerAccountRepository;
    private final CostCenterRepository costCenterRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final JournalEntryLineRepository journalEntryLineRepository;
    private final FiscalPeriodRepository fiscalPeriodRepository;
    private final CurrencyExchangeRateService exchangeRateService;

    @Override
    @Transactional
    public JournalEntry post(PostJournalCommand command) {
        // ---- command basics -------------------------------------------------
        if (command == null) {
            throw new InvalidRequestException("Posting payload is required");
        }
        if (isBlank(command.getEntryNumber())) {
            throw new InvalidRequestException("Journal entry number is required");
        }
        if (command.getEntryDate() == null) {
            throw new InvalidRequestException("Journal entry date is required");
        }
        if (isBlank(command.getDescription())) {
            throw new InvalidRequestException("Journal description is required");
        }
        if (command.getFiscalYearId() == null) {
            throw new InvalidRequestException("Fiscal year is required");
        }

        // ---- 2. fiscal-year-open guard --------------------------------------
        FiscalYear fiscalYear = fiscalYearRepository.findById(command.getFiscalYearId())
                .orElseThrow(() -> new RecordNotFoundException("Fiscal year not found: " + command.getFiscalYearId()));
        if (!STATUS_OPEN.equals(fiscalYear.getStatus())) {
            throw new InvalidRequestException("Fiscal year " + fiscalYear.getYearName()
                    + " is not OPEN (status: " + fiscalYear.getStatus() + ") — journal cannot be posted");
        }

        // ---- 3. source-document uniqueness (pre-check) ----------------------
        if (command.getSourceDocumentType() != null && command.getSourceDocumentId() != null
                && journalEntryRepository.existsBySourceDocumentTypeAndSourceDocumentIdAndStatus(
                        command.getSourceDocumentType(), command.getSourceDocumentId(), STATUS_POSTED)) {
            throw new InvalidRequestException("A journal entry is already POSTED for source "
                    + command.getSourceDocumentType() + " #" + command.getSourceDocumentId());
        }

        // ---- 1. balanced-journal validation ---------------------------------
        List<PostJournalLine> lines = command.getLines();
        if (lines == null || lines.isEmpty()) {
            throw new InvalidRequestException("Journal must contain at least one line");
        }
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        for (PostJournalLine line : lines) {
            validateLine(line);
            totalDebit = totalDebit.add(nonNull(line.getDebitAmount()));
            totalCredit = totalCredit.add(nonNull(line.getCreditAmount()));
        }
        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new InvalidRequestException("Journal is not balanced: total debits "
                    + totalDebit.toPlainString() + " != total credits " + totalCredit.toPlainString());
        }
        if (totalDebit.signum() == 0) {
            throw new InvalidRequestException("Journal total must be greater than zero");
        }

        // ---- atomic posting --------------------------------------------------
        try {
            JournalEntry journal = new JournalEntry();
            journal.setEntryNumber(command.getEntryNumber());
            journal.setEntryDate(command.getEntryDate());
            journal.setDescription(command.getDescription());
            journal.setStatus(STATUS_POSTED);
            journal.setFiscalYear(fiscalYear);
            journal.setSourceDocumentType(command.getSourceDocumentType());
            journal.setSourceDocumentId(command.getSourceDocumentId());
            for (FiscalPeriod period : fiscalPeriodRepository
                    .findByFiscalYearIdAndDeletedFalseOrderByStartDateAsc(fiscalYear.getId())) {
                if ("OPEN".equalsIgnoreCase(period.getStatus())
                        && period.getStartDate() != null && period.getEndDate() != null
                        && !command.getEntryDate().isBefore(period.getStartDate())
                        && !command.getEntryDate().isAfter(period.getEndDate())) {
                    journal.setFiscalPeriodId(period.getId());
                    journal.setFiscalPeriod(period);
                    break;
                }
            }
            journal = journalEntryRepository.save(journal);

            Map<Long, BigDecimal> balanceDeltas = new HashMap<>();
            int lineNumber = 1;
            for (PostJournalLine line : lines) {
                LedgerAccount ledgerAccount = ledgerAccountRepository.findById(line.getLedgerAccountId())
                        .orElseThrow(() -> new InvalidRequestException("Ledger account not found: " + line.getLedgerAccountId()));
                if (ledgerAccount.getFiscalYear() == null
                        || !ledgerAccount.getFiscalYear().getId().equals(fiscalYear.getId())) {
                    throw new InvalidRequestException("Ledger account " + ledgerAccount.getAccountNumber()
                            + " belongs to fiscal year "
                            + (ledgerAccount.getFiscalYear() == null ? "?" : ledgerAccount.getFiscalYear().getYearName())
                            + ", not " + fiscalYear.getYearName());
                }

                JournalEntryLine journalLine = new JournalEntryLine();
                journalLine.setJournalEntry(journal);
                journalLine.setLedgerAccount(ledgerAccount);
                journalLine.setCostCenter(resolveCostCenter(line.getCostCenterId()));
                journalLine.setCampusId(line.getCampusId());
                journalLine.setLineNumber(lineNumber++);
                BigDecimal debitAmount = nonNull(line.getDebitAmount());
                BigDecimal creditAmount = nonNull(line.getCreditAmount());
                journalLine.setDebitAmount(debitAmount);
                journalLine.setCreditAmount(creditAmount);
                journalLine.setNarration(line.getNarration());

                CurrencyExchangeRateService.ExchangeRateSnapshot rate =
                        exchangeRateService.resolve(line.getCurrency(), command.getEntryDate());
                journalLine.setCurrency(rate.currencyCode());
                journalLine.setFxRate(rate.rate());
                journalLine.setExchangeRateVersionId(rate.versionId());
                journalLine.setBaseDebit(debitAmount.multiply(rate.rate()));
                journalLine.setBaseCredit(creditAmount.multiply(rate.rate()));
                journalEntryLineRepository.save(journalLine);

                // signed delta in the account's own direction, in base currency
                BigDecimal signed = journalLine.getBaseDebit().subtract(journalLine.getBaseCredit());
                if (NORMAL_CREDIT.equals(ledgerAccount.getNormalBalance())) {
                    signed = signed.negate();
                }
                balanceDeltas.merge(ledgerAccount.getId(), signed, BigDecimal::add);
            }

            // ledger balances updated in the same transaction as the posting
            for (Map.Entry<Long, BigDecimal> entry : balanceDeltas.entrySet()) {
                LedgerAccount account = ledgerAccountRepository.findById(entry.getKey())
                        .orElseThrow(() -> new InvalidRequestException("Ledger account not found: " + entry.getKey()));
                account.setCurrentBalance(account.getCurrentBalance().add(entry.getValue()));
                ledgerAccountRepository.save(account);
            }

            return journal;
        } catch (DataIntegrityViolationException ex) {
            // DB-level guards: uk_journal_entry_number or a race on
            // uk_journal_source_posted (the partial unique index is the final arbiter).
            log.warn("Journal posting rejected by database constraint: {}", ex.getMostSpecificCause().getMessage());
            throw new InvalidRequestException("Journal could not be posted: "
                    + ex.getMostSpecificCause().getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public JournalEntry findById(Long id) {
        return journalEntryRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Journal entry not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JournalEntry> findAll(Pageable pageable) {
        return journalEntryRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JournalEntryLine> findLines(Long journalEntryId) {
        return journalEntryLineRepository.findByJournalEntryIdOrderByLineNumberAsc(journalEntryId);
    }

    // ---- helpers ------------------------------------------------------------

    private void validateLine(PostJournalLine line) {
        if (line == null) {
            throw new InvalidRequestException("Journal line cannot be null");
        }
        if (line.getLedgerAccountId() == null) {
            throw new InvalidRequestException("Every journal line requires a ledger account");
        }
        BigDecimal debit = nonNull(line.getDebitAmount());
        BigDecimal credit = nonNull(line.getCreditAmount());
        if (debit.signum() < 0 || credit.signum() < 0) {
            throw new InvalidRequestException("Journal line amounts cannot be negative");
        }
        boolean isDebit = debit.signum() > 0;
        boolean isCredit = credit.signum() > 0;
        if (isDebit == isCredit) {
            throw new InvalidRequestException("Each journal line must be exactly one leg — either a debit or a credit"
                    + (debit.signum() == 0 && credit.signum() == 0 ? " (both amounts are zero)" : " (both amounts are positive)"));
        }
    }

    private CostCenter resolveCostCenter(Long costCenterId) {
        if (costCenterId == null) {
            return null;
        }
        return costCenterRepository.findById(costCenterId).orElse(null);
    }

    private BigDecimal nonNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
