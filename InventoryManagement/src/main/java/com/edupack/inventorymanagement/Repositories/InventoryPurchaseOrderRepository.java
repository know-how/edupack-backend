package com.edupack.inventorymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.inventorymanagement.Models.InventoryPurchaseOrder;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.Repositories
 * @Date 09/10/2023
 */
@Repository
public interface InventoryPurchaseOrderRepository extends BaseDao<InventoryPurchaseOrder> {
    boolean existsByPurchaseOrderNumber(String purchaseOrderNumber);
    boolean existsByPurchaseOrderNumberAndIdIsNot(String purchaseOrderNumber, Long id);
}
