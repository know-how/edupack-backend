package com.edupack.inventorymanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.inventorymanagement.Models.InventoryStockAdjustment;
import com.edupack.inventorymanagement.services.commands.CreateStockAdjustment;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services
 * @Date 10/10/2023
 */
public interface InventoryStockAdjustmentService extends DomainService<InventoryStockAdjustment, CreateStockAdjustment,CreateStockAdjustment> {
}
