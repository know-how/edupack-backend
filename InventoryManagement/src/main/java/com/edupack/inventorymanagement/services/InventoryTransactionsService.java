package com.edupack.inventorymanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Models.InventoryTransaction;
import com.edupack.inventorymanagement.services.commands.CreateStockTransaction;
import com.edupack.inventorymanagement.services.commands.CreateStockTransfer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services
 * @Date 10/10/2023
 */
public interface InventoryTransactionsService
        extends DomainService<InventoryTransaction, CreateStockTransaction, CreateStockTransaction> {
    Page<InventoryTransaction> findByProductId(Long productId, Pageable pageable);

    int getOnHandQuantity(Long productId, Long warehouseId);

    int getOnHandQuantity(Long productId);

    List<InventoryProduct> findLowStockProducts();

    InventoryTransaction transfer(CreateStockTransfer createStockTransfer);

    /**
     * Records an adjustment transaction whose quantity may be signed. This is
     * used internally by the stock adjustment workflow where a negative
     * quantity represents an outflow.
     */
    InventoryTransaction createAdjustmentTransaction(CreateStockTransaction createStockTransaction);
}
