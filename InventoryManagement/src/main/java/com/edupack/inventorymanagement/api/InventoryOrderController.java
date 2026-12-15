package com.edupack.inventorymanagement.api;

import com.edupack.inventorymanagement.Models.InventoryPurchaseOrder;
import com.edupack.inventorymanagement.Models.InventorySalesOrder;
import com.edupack.inventorymanagement.services.InventoryPurchaseOrderService;
import com.edupack.inventorymanagement.services.InventorySalesOrderService;
import com.edupack.inventorymanagement.services.commands.CreatePurchaseOrder;
import com.edupack.inventorymanagement.services.commands.CreateSalesOrder;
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
 * REST Controller for Order Management
 * Handles both purchase orders and sales orders
 */
@RestController
@RequestMapping("/api/v1/inventory/orders")
@RequiredArgsConstructor
@Tag(name = "Inventory Orders", description = "Purchase and sales order management endpoints")
public class InventoryOrderController {

    private final InventoryPurchaseOrderService purchaseOrderService;
    private final InventorySalesOrderService salesOrderService;

    // Purchase Orders
    @PostMapping("/purchase")
    @Operation(summary = "Create purchase order", description = "Creates a new purchase order")
    public ResponseEntity<InventoryPurchaseOrder> createPurchaseOrder(
            @Valid @RequestBody CreatePurchaseOrder createPurchaseOrder) {
        InventoryPurchaseOrder order = purchaseOrderService.create(createPurchaseOrder);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @PutMapping("/purchase/{id}")
    @Operation(summary = "Update purchase order", description = "Updates an existing purchase order")
    public ResponseEntity<InventoryPurchaseOrder> updatePurchaseOrder(
            @PathVariable Long id,
            @Valid @RequestBody CreatePurchaseOrder updatePurchaseOrder) {
        updatePurchaseOrder.setId(id);
        InventoryPurchaseOrder order = purchaseOrderService.update(updatePurchaseOrder);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/purchase/{id}")
    @Operation(summary = "Get purchase order by ID", description = "Retrieves a purchase order by ID")
    public ResponseEntity<InventoryPurchaseOrder> getPurchaseOrderById(@PathVariable Long id) {
        InventoryPurchaseOrder order = purchaseOrderService.findById(id);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/purchase")
    @Operation(summary = "Get all purchase orders", description = "Retrieves all purchase orders")
    public ResponseEntity<Page<InventoryPurchaseOrder>> getAllPurchaseOrders(Pageable pageable) {
        Page<InventoryPurchaseOrder> orders = purchaseOrderService.findAll(pageable, null);
        return ResponseEntity.ok(orders);
    }

    @DeleteMapping("/purchase/{id}")
    @Operation(summary = "Delete purchase order", description = "Deletes a purchase order by ID")
    public ResponseEntity<Void> deletePurchaseOrder(@PathVariable Long id) {
        purchaseOrderService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Sales Orders
    @PostMapping("/sales")
    @Operation(summary = "Create sales order", description = "Creates a new sales order")
    public ResponseEntity<InventorySalesOrder> createSalesOrder(
            @Valid @RequestBody CreateSalesOrder createSalesOrder) {
        InventorySalesOrder order = salesOrderService.create(createSalesOrder);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @PutMapping("/sales/{id}")
    @Operation(summary = "Update sales order", description = "Updates an existing sales order")
    public ResponseEntity<InventorySalesOrder> updateSalesOrder(
            @PathVariable Long id,
            @Valid @RequestBody CreateSalesOrder updateSalesOrder) {
        updateSalesOrder.setId(id);
        InventorySalesOrder order = salesOrderService.update(updateSalesOrder);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/sales/{id}")
    @Operation(summary = "Get sales order by ID", description = "Retrieves a sales order by ID")
    public ResponseEntity<InventorySalesOrder> getSalesOrderById(@PathVariable Long id) {
        InventorySalesOrder order = salesOrderService.findById(id);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/sales")
    @Operation(summary = "Get all sales orders", description = "Retrieves all sales orders")
    public ResponseEntity<Page<InventorySalesOrder>> getAllSalesOrders(Pageable pageable) {
        Page<InventorySalesOrder> orders = salesOrderService.findAll(pageable, null);
        return ResponseEntity.ok(orders);
    }

    @DeleteMapping("/sales/{id}")
    @Operation(summary = "Delete sales order", description = "Deletes a sales order by ID")
    public ResponseEntity<Void> deleteSalesOrder(@PathVariable Long id) {
        salesOrderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
