package com.edupack.inventorymanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.inventorymanagement.Models.InventoryTransaction;
import com.edupack.inventorymanagement.services.commands.CreateStockTransaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services
 * @Date 10/10/2023
 */
public interface InventoryTransactionsService
        extends DomainService<InventoryTransaction, CreateStockTransaction, CreateStockTransaction> {
    Page<InventoryTransaction> findByProductId(Long productId, Pageable pageable);
}
