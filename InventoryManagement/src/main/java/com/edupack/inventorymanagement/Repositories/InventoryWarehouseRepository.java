package com.edupack.inventorymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.inventorymanagement.Models.InventoryWarehouse;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.Repositories
 * @Date 09/10/2023
 */
@Repository
public interface InventoryWarehouseRepository extends BaseDao<InventoryWarehouse> {
    boolean existsByCode(String code);
    boolean existsByCodeAndIdIsNot(String code,Long id);
}
