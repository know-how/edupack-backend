package com.edupack.inventorymanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.inventorymanagement.Models.InventoryValuation;
import com.edupack.inventorymanagement.services.commands.CreateInventoryValuation;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services
 * @Date 09/10/2023
 */
public interface InventoryValuationService extends DomainService<InventoryValuation, CreateInventoryValuation,CreateInventoryValuation> {
    List<InventoryValuation> recalculate();
}
