package com.edupack.billing.api;

import com.edupack.billing.Model.Invoice;
import com.edupack.billing.Model.InvoiceLine;
import com.edupack.billing.Model.StudentAccount;
import com.edupack.billing.Repositories.StudentAccountRepository;
import com.edupack.billing.services.InvoiceService;
import com.edupack.billing.services.commands.CreateInvoiceCommand;
import com.edupack.billing.services.serviceImpl.FeeBillingService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Billing — Invoices")
@RequestMapping("/api/billing/invoices")
@AllArgsConstructor
public class InvoiceController {

    private final InvoiceService service;
    private final FeeBillingService feeBillingService;
    private final StudentAccountRepository studentAccountRepository;

    @GetMapping({"/all", "/", ""})
    @Operation(summary = "List all invoices")
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(service.findAll(Pageable.unpaged()).getContent());
    }

    @GetMapping("/pageable")
    @Operation(summary = "Page through invoices")
    public Page<Invoice> pageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        return service.findAll(PageRequest.of(page, size, toSort(sort)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an invoice by id")
    public Invoice findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "Get the lines of an invoice")
    public List<InvoiceLine> lines(@PathVariable Long id) {
        return service.findLines(id);
    }

    @GetMapping("/preview/{studentAccountId}")
    @Operation(summary = "Preview invoice lines generated from the student account active fee structure")
    public Map<String, Object> preview(
            @PathVariable Long studentAccountId,
            @RequestParam Long fiscalYearId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long programId,
            @RequestParam(required = false) Long academicYearId) {
        StudentAccount account = studentAccountRepository.findById(studentAccountId)
                .orElseThrow(() -> new RecordNotFoundException("Student account not found: " + studentAccountId));
        FeeBillingService.PreparedInvoice prepared = feeBillingService.prepare(account, fiscalYearId,
                date == null ? LocalDate.now() : date, programId, academicYearId);
        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Object> accountSummary = new LinkedHashMap<>();
        accountSummary.put("id", account.getId());
        accountSummary.put("accountNumber", account.getAccountNumber());
        accountSummary.put("currency", account.getCurrency());
        result.put("studentAccount", accountSummary);
        Map<String, Object> structure = null;
        if (prepared.getFeeStructureId() != null) {
            structure = new LinkedHashMap<>();
            structure.put("id", prepared.getFeeStructureId());
            structure.put("name", prepared.getFeeStructureName());
            structure.put("version", prepared.getFeeStructureVersion());
            structure.put("program", prepared.getProgramName());
            structure.put("academicYearId", prepared.getAcademicYearId());
            structure.put("academicYear", prepared.getAcademicYearName());
            structure.put("currency", prepared.getCurrency());
        }
        result.put("feeStructure", structure);
        result.put("lines", prepared.getLineSummaries());
        result.put("subtotal", prepared.getSubtotal());
        result.put("discountTotal", prepared.getDiscountTotal());
        result.put("totalAmount", prepared.getTotal());
        result.put("billable", prepared.isBillable());
        result.put("skipReason", prepared.getSkipReason());
        return result;
    }

    @PostMapping("/generate/{studentAccountId}")
    @Operation(summary = "Generate an invoice from the student active fee structure, discounts and waivers")
    public Invoice generate(@PathVariable Long studentAccountId, @RequestBody Map<String, Object> body) {
        if (body == null || body.get("fiscalYearId") == null) {
            throw new InvalidRequestException("fiscalYearId is required");
        }
        Long fiscalYearId = asLong(body.get("fiscalYearId"), "fiscalYearId");
        Long billingRunId = asLong(body.get("billingRunId"), "billingRunId");
        Long issuedBy = asLong(body.get("issuedBy"), "issuedBy");
        LocalDate invoiceDate = asDate(body.get("invoiceDate"));
        LocalDate dueDate = asDate(body.get("dueDate"));
        boolean issue = Boolean.TRUE.equals(body.get("issue"));
        StudentAccount account = studentAccountRepository.findById(studentAccountId)
                .orElseThrow(() -> new RecordNotFoundException("Student account not found: " + studentAccountId));
        FeeBillingService.PreparedInvoice prepared = feeBillingService.prepare(account, fiscalYearId,
                invoiceDate == null ? LocalDate.now() : invoiceDate, null, null);
        if (prepared.getFeeStructureId() == null || prepared.getLines().isEmpty()) {
            throw new InvalidRequestException(prepared.getSkipReason() == null
                    ? "No fee structure lines available" : prepared.getSkipReason());
        }
        LocalDate date = invoiceDate == null ? LocalDate.now() : invoiceDate;
        LocalDate due = dueDate == null ? date.plusDays(30) : dueDate;
        CreateInvoiceCommand command = prepared.toCommand(account.getId(), fiscalYearId, billingRunId,
                date, due, issuedBy);
        Invoice invoice = service.create(command);
        if (issue) {
            return service.issue(invoice.getId(), issuedBy);
        }
        return invoice;
    }

    private Long asLong(Object value, String field) {
        if (value == null) return null;
        if (value instanceof Number number) return number.longValue();
        try {
            String text = String.valueOf(value).trim();
            return text.isEmpty() ? null : Long.parseLong(text);
        } catch (NumberFormatException ex) {
            throw new InvalidRequestException(field + " must be a number");
        }
    }

    private LocalDate asDate(Object value) {
        if (value == null) return null;
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) return null;
        try {
            return LocalDate.parse(text);
        } catch (Exception ex) {
            throw new InvalidRequestException("Invalid date: " + text);
        }
    }

    @PostMapping({"/", ""})
    @Operation(summary = "Create a DRAFT invoice")
    public Invoice create(@RequestBody CreateInvoiceCommand command) {
        return service.create(command);
    }

    @PostMapping("/{id}/issue")
    @Operation(summary = "Issue an invoice — posts its balanced journal (DR AR, CR revenue)")
    public Invoice issue(@PathVariable Long id, @RequestBody(required = false) Map<String, Long> body) {
        Long issuedBy = body == null ? null : body.get("issuedBy");
        return service.issue(id, issuedBy);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a DRAFT invoice")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    private Sort toSort(String[] sort) {
        if (sort == null || sort.length == 0) {
            return Sort.by(Sort.Direction.ASC, "id");
        }
        Sort.Direction direction = sort.length > 1 && "desc".equalsIgnoreCase(sort[1])
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(direction, sort[0]);
    }
}
