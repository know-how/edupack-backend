package com.edupack.inventorymanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.inventorymanagement.Models.InventorySalesOrder;
import com.edupack.inventorymanagement.services.commands.CreateSalesOrder;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services
 * @Date 10/10/2023
 */
public interface InventorySalesOrderService extends DomainService<InventorySalesOrder, CreateSalesOrder,CreateSalesOrder> {
}
