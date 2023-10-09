package com.edupack.inventorymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.inventorymanagement.Models.InventoryStockAdjustment;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.Repositories
 * @Date 09/10/2023
 */
@Repository
public interface InventoryStockAdjustmentRepository extends BaseDao<InventoryStockAdjustment> {
}
