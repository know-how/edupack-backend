package com.edupack.billing.api;

import com.edupack.billing.Model.PaymentAllocation;
import com.edupack.billing.services.PaymentAllocationService;
import com.edupack.billing.services.commands.CreatePaymentAllocationCommand;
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

@RestController
@Tag(name = "Billing — Payment Allocations")
@RequestMapping("/api/billing/allocations")
@AllArgsConstructor
public class PaymentAllocationController {

    private final PaymentAllocationService service;

    @GetMapping({"/all", "/", ""})
    @Operation(summary = "List all payment allocations")
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(service.findAll(Pageable.unpaged()).getContent());
    }

    @GetMapping("/pageable")
    @Operation(summary = "Page through payment allocations")
    public Page<PaymentAllocation> pageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        return service.findAll(PageRequest.of(page, size, toSort(sort)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a payment allocation by id")
    public PaymentAllocation findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping({"/", ""})
    @Operation(summary = "Allocate a payment — posts its journal (DR Bank, CR AR) and applies it to the invoice")
    public PaymentAllocation allocate(@RequestBody CreatePaymentAllocationCommand command) {
        return service.allocate(command);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a payment allocation")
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
