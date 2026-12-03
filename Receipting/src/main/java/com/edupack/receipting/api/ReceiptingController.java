package com.edupack.receipting.api;

import com.edupack.billing.Model.PaymentAllocation;
import com.edupack.receipting.Models.Receipt;
import com.edupack.receipting.services.ReceiptingReceiptService;
import com.edupack.receipting.services.commands.CaptureReceiptCommand;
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

@RestController
@Tag(name = "Receipting")
@RequestMapping("/api/receipting")
@AllArgsConstructor
public class ReceiptingController {

    private final ReceiptingReceiptService service;

    @GetMapping({"/receipts/all", "/receipts", "/receipts/"})
    @Operation(summary = "List all receipts")
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(service.findAll(Pageable.unpaged()).getContent());
    }

    @GetMapping("/receipts/pageable")
    @Operation(summary = "Page through receipts")
    public Page<Receipt> pageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        return service.findAll(PageRequest.of(page, size, toSort(sort)));
    }

    @GetMapping("/receipts/{id}")
    @Operation(summary = "Get a receipt by id")
    public Receipt findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/receipts/{id}/allocations")
    @Operation(summary = "Get the invoice allocations of a receipt")
    public List<PaymentAllocation> allocations(@PathVariable Long id) {
        return service.findAllocations(id);
    }

    @PostMapping({"/receipts/capture", "/receipts"})
    @Operation(summary = "Capture a payment as a receipt — allocates across invoices and posts its journal (DR Bank, CR AR)")
    public Receipt capture(@RequestBody CaptureReceiptCommand command) {
        return service.capture(command);
    }

    @PostMapping("/receipts/{id}/cancel")
    @Operation(summary = "Cancel a non-posted receipt")
    public Receipt cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @DeleteMapping("/receipts/{id}")
    @Operation(summary = "Soft-delete a receipt")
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
