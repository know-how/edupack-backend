package com.edupack.inventorymanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.inventorymanagement.Models.InventoryCustomer;
import com.edupack.inventorymanagement.services.commands.CreateCustomer;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services
 * @Date 09/10/2023
 */
public interface InventoryCustomerService extends DomainService<InventoryCustomer, CreateCustomer,CreateCustomer> {
}
