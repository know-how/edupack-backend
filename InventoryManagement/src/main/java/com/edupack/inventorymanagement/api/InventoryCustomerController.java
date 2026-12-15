package com.edupack.inventorymanagement.api;

import com.edupack.inventorymanagement.Models.InventoryCustomer;
import com.edupack.inventorymanagement.services.InventoryCustomerService;
import com.edupack.inventorymanagement.services.commands.CreateCustomer;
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
 * REST Controller for Inventory Customer Management
 * Provides CRUD operations for inventory customers
 */
@RestController
@RequestMapping("/api/v1/inventory/customers")
@RequiredArgsConstructor
@Tag(name = "Inventory Customers", description = "Inventory customer management endpoints")
public class InventoryCustomerController {

    private final InventoryCustomerService customerService;

    @PostMapping
    @Operation(summary = "Create a new customer", description = "Creates a new inventory customer")
    public ResponseEntity<InventoryCustomer> createCustomer(@Valid @RequestBody CreateCustomer createCustomer) {
        InventoryCustomer customer = customerService.create(createCustomer);
        return ResponseEntity.status(HttpStatus.CREATED).body(customer);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a customer", description = "Updates an existing inventory customer")
    public ResponseEntity<InventoryCustomer> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CreateCustomer updateCustomer) {
        updateCustomer.setId(id);
        InventoryCustomer customer = customerService.update(updateCustomer);
        return ResponseEntity.ok(customer);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID", description = "Retrieves a customer by its ID")
    public ResponseEntity<InventoryCustomer> getCustomerById(@PathVariable Long id) {
        InventoryCustomer customer = customerService.findById(id);
        return ResponseEntity.ok(customer);
    }

    @GetMapping
    @Operation(summary = "Get all customers", description = "Retrieves all customers with pagination")
    public ResponseEntity<Page<InventoryCustomer>> getAllCustomers(Pageable pageable) {
        Page<InventoryCustomer> customers = customerService.findAll(pageable, null);
        return ResponseEntity.ok(customers);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a customer", description = "Deletes a customer by ID")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
