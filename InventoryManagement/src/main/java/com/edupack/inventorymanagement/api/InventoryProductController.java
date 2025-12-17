package com.edupack.inventorymanagement.api;

import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.services.InventoryProductService;
import com.edupack.inventorymanagement.services.commands.CreateProduct;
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
 * REST Controller for Inventory Product Management
 * Provides CRUD operations for inventory products
 */
@RestController
@RequestMapping("/api/v1/inventory/products")
@RequiredArgsConstructor
@Tag(name = "Inventory Products", description = "Inventory product management endpoints")
public class InventoryProductController {

    private final InventoryProductService productService;

    @PostMapping
    @Operation(summary = "Create a new product", description = "Creates a new inventory product")
    public ResponseEntity<InventoryProduct> createProduct(@Valid @RequestBody CreateProduct createProduct) {
        InventoryProduct product = productService.create(createProduct);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a product", description = "Updates an existing inventory product")
    public ResponseEntity<InventoryProduct> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody CreateProduct updateProduct) {
        InventoryProduct product = productService.update(updateProduct);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieves a product by its ID")
    public ResponseEntity<InventoryProduct> getProductById(@PathVariable Long id) {
        InventoryProduct product = productService.findById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping
    @Operation(summary = "Get all products", description = "Retrieves all inventory products with pagination")
    public ResponseEntity<Page<InventoryProduct>> getAllProducts(Pageable pageable) {
        Page<InventoryProduct> products = productService.findAll(pageable);
        return ResponseEntity.ok(products);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product", description = "Deletes an inventory product by ID")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search products", description = "Search products by item name or code")
    public ResponseEntity<Page<InventoryProduct>> searchProducts(
            @RequestParam(required = false) String itemName,
            @RequestParam(required = false) String itemCode,
            Pageable pageable) {
        Page<InventoryProduct> products = productService.search(itemName, itemCode, pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock products", description = "Retrieves products below reorder level")
    public ResponseEntity<Page<InventoryProduct>> getLowStockProducts(Pageable pageable) {
        Page<InventoryProduct> products = productService.findLowStockProducts(pageable);
        return ResponseEntity.ok(products);
    }
}
