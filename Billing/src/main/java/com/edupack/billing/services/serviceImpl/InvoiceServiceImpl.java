package com.edupack.billing.services.serviceImpl;

import com.edupack.billing.Model.BillingRun;
import com.edupack.billing.Model.Invoice;
import com.edupack.billing.Model.InvoiceLine;
import com.edupack.billing.Model.StudentAccount;
import com.edupack.billing.Repositories.BillingRunRepository;
import com.edupack.billing.Repositories.InvoiceLineRepository;
import com.edupack.billing.Repositories.InvoiceRepository;
import com.edupack.billing.Repositories.StudentAccountRepository;
import com.edupack.billing.services.InvoiceService;
import com.edupack.billing.services.commands.CreateInvoiceCommand;
import com.edupack.billing.services.commands.CreateInvoiceLineCommand;
import com.edupack.feesmanagement.Models.FeeStructure;
import com.edupack.feesmanagement.Models.FeeStructureItem;
import com.edupack.feesmanagement.Repositories.FeeStructureItemRepository;
import com.edupack.feesmanagement.Repositories.FeeStructureRepository;
import com.edupack.financialcore.Model.FiscalYear;
import com.edupack.financialcore.Repositories.FiscalYearRepository;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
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
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository repository;
    private final InvoiceLineRepository lineRepository;
    private final StudentAccountRepository studentAccountRepository;
    private final BillingRunRepository billingRunRepository;
    private final BillingJournalPoster journalPoster;
    private final FeeStructureRepository feeStructureRepository;
    private final FeeStructureItemRepository feeStructureItemRepository;
    private final FiscalYearRepository fiscalYearRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public Invoice create(CreateInvoiceCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Invoice payload is required");
        }
        if (command.getStudentAccountId() == null) {
            throw new InvalidRequestException("Student account is required");
        }
        if (command.getFiscalYearId() == null) {
            throw new InvalidRequestException("Fiscal year is required");
        }
        StudentAccount account = studentAccountRepository.findById(command.getStudentAccountId())
                .orElseThrow(() -> new RecordNotFoundException("Student account not found: " + command.getStudentAccountId()));
        if (!account.isActive() || account.isDeleted()) {
            throw new InvalidRequestException("Student account " + account.getAccountNumber() + " is not active");
        }
        List<CreateInvoiceLineCommand> lineCommands = command.getLines();
        if (lineCommands == null || lineCommands.isEmpty()) {
            throw new InvalidRequestException("Invoice must contain at least one line");
        }

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(generateInvoiceNumber());
        invoice.setStudentAccount(account);
        if (command.getBillingRunId() != null) {
            BillingRun run = billingRunRepository.findById(command.getBillingRunId())
                    .orElseThrow(() -> new RecordNotFoundException("Billing run not found: " + command.getBillingRunId()));
            invoice.setBillingRun(run);
        }
        if (command.getFeeStructureId() != null) {
            FeeStructure structure = feeStructureRepository.findById(command.getFeeStructureId())
                    .filter(s -> !s.isDeleted())
                    .orElseThrow(() -> new RecordNotFoundException("Fee structure not found: " + command.getFeeStructureId()));
            invoice.setFeeStructure(structure);
            invoice.setFeeStructureVersion(structure.getStructureVersion());
        }
        FiscalYear fiscalYear = fiscalYearRepository.findById(command.getFiscalYearId())
                .orElseThrow(() -> new RecordNotFoundException("Fiscal year not found: " + command.getFiscalYearId()));
        invoice.setFiscalYearId(command.getFiscalYearId());
        invoice.setFiscalYear(fiscalYear);
        if (command.getIssuedBy() != null) {
            invoice.setIssuedByUser(userRepository.findById(command.getIssuedBy()).orElse(null));
        }
        invoice.setInvoiceDate(command.getInvoiceDate() == null ? LocalDate.now() : command.getInvoiceDate());
        invoice.setDueDate(command.getDueDate() == null ? invoice.getInvoiceDate().plusDays(30) : command.getDueDate());
        invoice.setCurrency(command.getCurrency() == null ? account.getCurrency() : command.getCurrency());
        invoice.setTaxTotal(command.getTaxTotal() == null ? BigDecimal.ZERO : command.getTaxTotal());
        invoice.setIssuedBy(command.getIssuedBy());
        invoice.setNotes(command.getNotes());
        invoice.setStatus("DRAFT");
        repository.save(invoice);

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal discountTotal = BigDecimal.ZERO;
        int lineNumber = 1;
        for (CreateInvoiceLineCommand lineCommand : lineCommands) {
            if (lineCommand.getUnitAmount() == null) {
                throw new InvalidRequestException("Every invoice line requires a unit amount");
            }
            BigDecimal quantity = lineCommand.getQuantity() == null ? BigDecimal.ONE : lineCommand.getQuantity();
            BigDecimal discount = lineCommand.getDiscountAmount() == null ? BigDecimal.ZERO : lineCommand.getDiscountAmount();
            if (discount.signum() < 0) {
                throw new InvalidRequestException("Invoice line discount cannot be negative");
            }
            BigDecimal gross = quantity.multiply(lineCommand.getUnitAmount());
            if (discount.compareTo(gross) > 0) {
                throw new InvalidRequestException("Invoice line discount cannot exceed the line gross amount");
            }
            BigDecimal lineAmount = gross.subtract(discount);

            InvoiceLine line = new InvoiceLine();
            line.setInvoice(invoice);
            FeeStructureItem structureItem = null;
            if (lineCommand.getFeeStructureItemId() != null) {
                structureItem = feeStructureItemRepository.findById(lineCommand.getFeeStructureItemId())
                        .filter(i -> !i.isDeleted())
                        .orElseThrow(() -> new RecordNotFoundException(
                                "Fee structure item not found: " + lineCommand.getFeeStructureItemId()));
                line.setFeeStructureItem(structureItem);
            }
            Long feeItemId = lineCommand.getFeeItemId();
            if (feeItemId == null && structureItem != null && structureItem.getFeeItem() != null) {
                feeItemId = structureItem.getFeeItem().getId();
            }
            line.setFeeItemId(feeItemId);
            line.setLineNumber(lineNumber++);
            line.setLineType(lineCommand.getLineType() == null ? "OTHER" : lineCommand.getLineType());
            line.setDescription(lineCommand.getDescription() == null ? "Charge" : lineCommand.getDescription());
            line.setQuantity(quantity);
            line.setUnitAmount(lineCommand.getUnitAmount());
            line.setDiscountAmount(discount);
            line.setLineAmount(lineAmount);
            line.setGlRevenueAccountId(lineCommand.getGlRevenueAccountId());
            line.setCostCenterId(lineCommand.getCostCenterId());
            line.setRefundable(lineCommand.isRefundable());
            lineRepository.save(line);
            subtotal = subtotal.add(gross);
            discountTotal = discountTotal.add(discount);
        }

        invoice.setSubtotal(subtotal);
        invoice.setDiscountTotal(discountTotal);
        BigDecimal total = subtotal.subtract(discountTotal).add(invoice.getTaxTotal());
        invoice.setTotalAmount(total);
        invoice.setTotalPaid(BigDecimal.ZERO);
        invoice.setTotalCredited(BigDecimal.ZERO);
        return repository.save(invoice);
    }

    @Override
    @Transactional
    public Invoice issue(Long id, Long issuedBy) {
        Invoice invoice = findById(id);
        if (!"DRAFT".equals(invoice.getStatus())) {
            throw new InvalidRequestException("Only DRAFT invoices can be issued (status: " + invoice.getStatus() + ")");
        }
        if (invoice.getTotalAmount().signum() <= 0) {
            throw new InvalidRequestException("Invoice " + invoice.getInvoiceNumber() + " has a zero total â€” nothing to post");
        }
        List<InvoiceLine> lines = lineRepository.findByInvoiceIdOrderByLineNumberAsc(invoice.getId());
        // Balanced journal (DR AR, CR revenue) via PostingService; the V2 partial
        // unique index uk_journal_source_posted guards against double-posting.
        journalPoster.postInvoice(invoice, lines);
        invoice.setStatus("ISSUED");
        invoice.setIssuedBy(issuedBy);
        return repository.save(invoice);
    }

    @Override
    @Transactional(readOnly = true)
    public Invoice findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Invoice not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Invoice> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceLine> findLines(Long invoiceId) {
        return lineRepository.findByInvoiceIdOrderByLineNumberAsc(invoiceId);
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        Invoice invoice = findById(id);
        if (!"DRAFT".equals(invoice.getStatus())) {
            throw new InvalidRequestException("Only DRAFT invoices can be deleted (status: " + invoice.getStatus() + ")");
        }
        invoice.setDeleted(true);
        invoice.setActive(false);
        repository.save(invoice);
    }

    private String generateInvoiceNumber() {
        String stamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long next = repository.count() + 1;
        return "INV-" + stamp + "-" + String.format("%05d", next);
    }
}

