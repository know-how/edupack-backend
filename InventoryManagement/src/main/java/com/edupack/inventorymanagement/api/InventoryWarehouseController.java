package com.edupack.inventorymanagement.api;

import com.edupack.inventorymanagement.Models.InventoryWarehouse;
import com.edupack.inventorymanagement.services.InventoryWarehouseService;
import com.edupack.inventorymanagement.services.commands.CreateWarehouse;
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
 * REST Controller for Warehouse Management
 * Provides CRUD operations for warehouses
 */
@RestController
@RequestMapping("/api/v1/inventory/warehouses")
@RequiredArgsConstructor
@Tag(name = "Inventory Warehouses", description = "Warehouse management endpoints")
public class InventoryWarehouseController {

    private final InventoryWarehouseService warehouseService;

    @PostMapping
    @Operation(summary = "Create a new warehouse", description = "Creates a new warehouse")
    public ResponseEntity<InventoryWarehouse> createWarehouse(@Valid @RequestBody CreateWarehouse createWarehouse) {
        InventoryWarehouse warehouse = warehouseService.create(createWarehouse);
        return ResponseEntity.status(HttpStatus.CREATED).body(warehouse);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a warehouse", description = "Updates an existing warehouse")
    public ResponseEntity<InventoryWarehouse> updateWarehouse(
            @PathVariable Long id,
            @Valid @RequestBody CreateWarehouse updateWarehouse) {
        updateWarehouse.setId(id);
        InventoryWarehouse warehouse = warehouseService.update(updateWarehouse);
        return ResponseEntity.ok(warehouse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get warehouse by ID", description = "Retrieves a warehouse by its ID")
    public ResponseEntity<InventoryWarehouse> getWarehouseById(@PathVariable Long id) {
        InventoryWarehouse warehouse = warehouseService.findById(id);
        return ResponseEntity.ok(warehouse);
    }

    @GetMapping
    @Operation(summary = "Get all warehouses", description = "Retrieves all warehouses with pagination")
    public ResponseEntity<Page<InventoryWarehouse>> getAllWarehouses(Pageable pageable) {
        Page<InventoryWarehouse> warehouses = warehouseService.findAll(pageable, null);
        return ResponseEntity.ok(warehouses);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a warehouse", description = "Deletes a warehouse by ID")
    public ResponseEntity<Void> deleteWarehouse(@PathVariable Long id) {
        warehouseService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search warehouses", description = "Search warehouses by name or code")
    public ResponseEntity<Page<InventoryWarehouse>> searchWarehouses(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            Pageable pageable) {
        StringBuilder query = new StringBuilder();
        if (name != null && !name.isBlank()) query.append("name:").append(name).append(",");
        if (code != null && !code.isBlank()) query.append("code:").append(code).append(",");
        Page<InventoryWarehouse> warehouses = warehouseService.findAll(pageable, query.length() == 0 ? null : query.toString());
        return ResponseEntity.ok(warehouses);
    }
}
