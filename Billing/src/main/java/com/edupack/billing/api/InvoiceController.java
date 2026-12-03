package com.edupack.billing.api;

import com.edupack.billing.Model.Invoice;
import com.edupack.billing.Model.InvoiceLine;
import com.edupack.billing.services.InvoiceService;
import com.edupack.billing.services.commands.CreateInvoiceCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Billing — Invoices")
@RequestMapping("/api/billing/invoices")
@AllArgsConstructor
public class InvoiceController {

    private final InvoiceService service;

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
