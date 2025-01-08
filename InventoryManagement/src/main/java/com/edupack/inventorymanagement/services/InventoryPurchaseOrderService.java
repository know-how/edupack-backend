package com.edupack.inventorymanagement.services;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.commons.service.DomainService;
import com.edupack.inventorymanagement.Models.InventoryPurchaseOrder;
import com.edupack.inventorymanagement.services.commands.CreatePurchaseOrder;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services
 * @Date 10/10/2023
 */
public interface InventoryPurchaseOrderService extends DomainService<InventoryPurchaseOrder, CreatePurchaseOrder,CreatePurchaseOrder> {
}
