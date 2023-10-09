package com.edupack.inventorymanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.inventorymanagement.Models.InventoryWarehouse;
import com.edupack.inventorymanagement.services.commands.CreateWarehouse;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services
 * @Date 09/10/2023
 */
public interface InventoryWarehouseService extends DomainService<InventoryWarehouse, CreateWarehouse, CreateWarehouse> {
}
