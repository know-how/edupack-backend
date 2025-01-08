package com.edupack.inventorymanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.inventorymanagement.Models.InventoryStockCount;
import com.edupack.inventorymanagement.services.commands.CreateStockCount;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services
 * @Date 10/10/2023
 */
public interface InventoryStockCountService extends DomainService<InventoryStockCount, CreateStockCount,CreateStockCount> {
}
