package com.edupack.inventorymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.Repositories
 * @Date 09/10/2023
 */
@Repository
public interface InventoryProductRepository extends BaseDao<InventoryProduct> {
    boolean existsByItemCode(String itemCode);
    boolean existsByItemCodeAndIdIsNot(String itemCode,Long id);
    List<InventoryProduct> findByIdIn(List<Long> ids);
}
