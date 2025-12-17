package com.edupack.Receipting.api;

import com.edupack.Receipting.Models.ReceiptingReceipt;
import com.edupack.Receipting.Models.ReceiptingSupplierInvoice;
import com.edupack.Receipting.services.ReceiptingReceiptService;
import com.edupack.Receipting.services.ReceiptingSupplierInvoiceService;
import com.edupack.Receipting.services.commands.CreateReceipt;
import com.edupack.Receipting.services.commands.CreateSupplierInvoice;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Receipting Management
 * Handles receipts and supplier invoice processing
 */
@RestController
@RequestMapping("/api/v1/receipting")
@RequiredArgsConstructor
@Tag(name = "Receipting", description = "Receipt and invoice management endpoints")
public class ReceiptingController {

    private final ReceiptingReceiptService receiptService;
    private final ReceiptingSupplierInvoiceService supplierInvoiceService;

    // Receipt Management
    @PostMapping("/receipts")
    @Operation(summary = "Create receipt", description = "Creates a new receipt")
    public ResponseEntity<ReceiptingReceipt> createReceipt(@Valid @RequestBody CreateReceipt createReceipt) {
        ReceiptingReceipt receipt = receiptService.create(createReceipt);
        return ResponseEntity.status(HttpStatus.CREATED).body(receipt);
    }

    @PutMapping("/receipts/{id}")
    @Operation(summary = "Update receipt", description = "Updates an existing receipt")
    public ResponseEntity<ReceiptingReceipt> updateReceipt(
            @PathVariable Long id,
            @Valid @RequestBody CreateReceipt updateReceipt) {
        ReceiptingReceipt receipt = receiptService.update(updateReceipt);
        return ResponseEntity.ok(receipt);
    }

    @GetMapping("/receipts/{id}")
    @Operation(summary = "Get receipt by ID", description = "Retrieves a receipt by its ID")
    public ResponseEntity<ReceiptingReceipt> getReceiptById(@PathVariable Long id) {
        ReceiptingReceipt receipt = receiptService.findById(id);
        return ResponseEntity.ok(receipt);
    }

    @GetMapping("/receipts")
    @Operation(summary = "Get all receipts", description = "Retrieves all receipts with pagination")
    public ResponseEntity<Page<ReceiptingReceipt>> getAllReceipts(Pageable pageable) {
        Page<ReceiptingReceipt> receipts = receiptService.findAll(pageable);
        return ResponseEntity.ok(receipts);
    }

    @DeleteMapping("/receipts/{id}")
    @Operation(summary = "Delete receipt", description = "Deletes a receipt by ID")
    public ResponseEntity<Void> deleteReceipt(@PathVariable Long id) {
        receiptService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Supplier Invoice Management
    @PostMapping("/invoices")
    @Operation(summary = "Create supplier invoice", description = "Creates a new supplier invoice")
    public ResponseEntity<ReceiptingSupplierInvoice> createSupplierInvoice(
            @Valid @RequestBody CreateSupplierInvoice createInvoice) {
        ReceiptingSupplierInvoice invoice = supplierInvoiceService.create(createInvoice);
        return ResponseEntity.status(HttpStatus.CREATED).body(invoice);
    }

    @PutMapping("/invoices/{id}")
    @Operation(summary = "Update supplier invoice", description = "Updates an existing supplier invoice")
    public ResponseEntity<ReceiptingSupplierInvoice> updateSupplierInvoice(
            @PathVariable Long id,
            @Valid @RequestBody CreateSupplierInvoice updateInvoice) {
        ReceiptingSupplierInvoice invoice = supplierInvoiceService.update(updateInvoice);
        return ResponseEntity.ok(invoice);
    }

    @GetMapping("/invoices/{id}")
    @Operation(summary = "Get invoice by ID", description = "Retrieves a supplier invoice by its ID")
    public ResponseEntity<ReceiptingSupplierInvoice> getSupplierInvoiceById(@PathVariable Long id) {
        ReceiptingSupplierInvoice invoice = supplierInvoiceService.findById(id);
        return ResponseEntity.ok(invoice);
    }

    @GetMapping("/invoices")
    @Operation(summary = "Get all invoices", description = "Retrieves all supplier invoices with pagination")
    public ResponseEntity<Page<ReceiptingSupplierInvoice>> getAllSupplierInvoices(Pageable pageable) {
        Page<ReceiptingSupplierInvoice> invoices = supplierInvoiceService.findAll(pageable);
        return ResponseEntity.ok(invoices);
    }

    @DeleteMapping("/invoices/{id}")
    @Operation(summary = "Delete invoice", description = "Deletes a supplier invoice by ID")
    public ResponseEntity<Void> deleteSupplierInvoice(@PathVariable Long id) {
        supplierInvoiceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/invoices/{id}/pay")
    @Operation(summary = "Mark invoice as paid", description = "Marks a supplier invoice as paid")
    public ResponseEntity<ReceiptingSupplierInvoice> markInvoiceAsPaid(@PathVariable Long id) {
        ReceiptingSupplierInvoice invoice = supplierInvoiceService.markAsPaid(id);
        return ResponseEntity.ok(invoice);
    }

    @GetMapping("/invoices/unpaid")
    @Operation(summary = "Get unpaid invoices", description = "Retrieves all unpaid supplier invoices")
    public ResponseEntity<Page<ReceiptingSupplierInvoice>> getUnpaidInvoices(Pageable pageable) {
        Page<ReceiptingSupplierInvoice> invoices = supplierInvoiceService.findUnpaid(pageable);
        return ResponseEntity.ok(invoices);
    }
}
