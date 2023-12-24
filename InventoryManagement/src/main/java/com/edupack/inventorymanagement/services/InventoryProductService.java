package com.edupack.inventorymanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.services.commands.CreateProduct;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services
 * @Date 09/10/2023
 */
public interface InventoryProductService extends DomainService<InventoryProduct, CreateProduct,CreateProduct> {
}
