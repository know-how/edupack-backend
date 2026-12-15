package com.edupack.inventorymanagement.api;

import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Models.InventoryStockAdjustment;
import com.edupack.inventorymanagement.Models.InventoryStockCount;
import com.edupack.inventorymanagement.Models.InventoryTransaction;
import com.edupack.inventorymanagement.api.dto.StockOnHandResponse;
import com.edupack.inventorymanagement.services.InventoryStockAdjustmentService;
import com.edupack.inventorymanagement.services.InventoryStockCountService;
import com.edupack.inventorymanagement.services.InventoryTransactionsService;
import com.edupack.inventorymanagement.services.commands.CreateStockAdjustment;
import com.edupack.inventorymanagement.services.commands.CreateStockCount;
import com.edupack.inventorymanagement.services.commands.CreateStockTransaction;
import com.edupack.inventorymanagement.services.commands.CreateStockTransfer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Stock Management
 * Handles stock adjustments, counts, and transactions
 */
@RestController
@RequestMapping("/api/v1/inventory/stock")
@RequiredArgsConstructor
@Tag(name = "Inventory Stock", description = "Stock management endpoints")
public class InventoryStockController {

    private final InventoryStockAdjustmentService stockAdjustmentService;
    private final InventoryStockCountService stockCountService;
    private final InventoryTransactionsService transactionsService;

    // Stock Adjustments
    @PostMapping("/adjustments")
    @Operation(summary = "Create stock adjustment", description = "Creates a new stock adjustment")
    public ResponseEntity<InventoryStockAdjustment> createAdjustment(
            @Valid @RequestBody CreateStockAdjustment createAdjustment) {
        InventoryStockAdjustment adjustment = stockAdjustmentService.create(createAdjustment);
        return ResponseEntity.status(HttpStatus.CREATED).body(adjustment);
    }

    @GetMapping("/adjustments")
    @Operation(summary = "Get all adjustments", description = "Retrieves all stock adjustments")
    public ResponseEntity<Page<InventoryStockAdjustment>> getAllAdjustments(Pageable pageable) {
        Page<InventoryStockAdjustment> adjustments = stockAdjustmentService.findAll(pageable, null);
        return ResponseEntity.ok(adjustments);
    }

    @GetMapping("/adjustments/{id}")
    @Operation(summary = "Get adjustment by ID", description = "Retrieves a stock adjustment by ID")
    public ResponseEntity<InventoryStockAdjustment> getAdjustmentById(@PathVariable Long id) {
        InventoryStockAdjustment adjustment = stockAdjustmentService.findById(id);
        return ResponseEntity.ok(adjustment);
    }

    // Stock Counts
    @PostMapping("/counts")
    @Operation(summary = "Create stock count", description = "Creates a new stock count")
    public ResponseEntity<InventoryStockCount> createStockCount(
            @Valid @RequestBody CreateStockCount createStockCount) {
        InventoryStockCount stockCount = stockCountService.create(createStockCount);
        return ResponseEntity.status(HttpStatus.CREATED).body(stockCount);
    }

    @GetMapping("/counts")
    @Operation(summary = "Get all stock counts", description = "Retrieves all stock counts")
    public ResponseEntity<Page<InventoryStockCount>> getAllStockCounts(Pageable pageable) {
        Page<InventoryStockCount> stockCounts = stockCountService.findAll(pageable, null);
        return ResponseEntity.ok(stockCounts);
    }

    @GetMapping("/counts/{id}")
    @Operation(summary = "Get stock count by ID", description = "Retrieves a stock count by ID")
    public ResponseEntity<InventoryStockCount> getStockCountById(@PathVariable Long id) {
        InventoryStockCount stockCount = stockCountService.findById(id);
        return ResponseEntity.ok(stockCount);
    }

    // Transactions
    @PostMapping("/transactions")
    @Operation(summary = "Create transaction", description = "Creates a new inventory transaction")
    public ResponseEntity<InventoryTransaction> createTransaction(
            @Valid @RequestBody CreateStockTransaction createTransaction) {
        InventoryTransaction transaction = transactionsService.create(createTransaction);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @GetMapping("/transactions")
    @Operation(summary = "Get all transactions", description = "Retrieves all inventory transactions")
    public ResponseEntity<Page<InventoryTransaction>> getAllTransactions(Pageable pageable) {
        Page<InventoryTransaction> transactions = transactionsService.findAll(pageable, null);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/{id}")
    @Operation(summary = "Get transaction by ID", description = "Retrieves a transaction by ID")
    public ResponseEntity<InventoryTransaction> getTransactionById(@PathVariable Long id) {
        InventoryTransaction transaction = transactionsService.findById(id);
        return ResponseEntity.ok(transaction);
    }

    @GetMapping("/transactions/product/{productId}")
    @Operation(summary = "Get transactions by product", description = "Retrieves all transactions for a specific product")
    public ResponseEntity<Page<InventoryTransaction>> getTransactionsByProduct(
            @PathVariable Long productId,
            Pageable pageable) {
        Page<InventoryTransaction> transactions = transactionsService.findByProductId(productId, pageable);
        return ResponseEntity.ok(transactions);
    }

    // Stock availability
    @GetMapping("/on-hand")
    @Operation(summary = "Get stock on hand", description = "Returns the quantity on hand for a product in a warehouse")
    public ResponseEntity<StockOnHandResponse> getOnHand(
            @RequestParam Long productId,
            @RequestParam Long warehouseId) {
        int quantityOnHand = transactionsService.getOnHandQuantity(productId, warehouseId);
        return ResponseEntity.ok(new StockOnHandResponse(productId, warehouseId, quantityOnHand));
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock products", description = "Returns products whose on-hand quantity is at or below the reorder level")
    public ResponseEntity<List<InventoryProduct>> getLowStockProducts() {
        return ResponseEntity.ok(transactionsService.findLowStockProducts());
    }

    @PostMapping("/transfers")
    @Operation(summary = "Transfer stock", description = "Moves stock from one warehouse to another")
    public ResponseEntity<InventoryTransaction> createTransfer(
            @Valid @RequestBody CreateStockTransfer createStockTransfer) {
        InventoryTransaction transaction = transactionsService.transfer(createStockTransfer);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }
}
