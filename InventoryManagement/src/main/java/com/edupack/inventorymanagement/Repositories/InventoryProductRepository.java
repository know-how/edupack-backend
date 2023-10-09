package com.edupack.inventorymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.Repositories
 * @Date 09/10/2023
 */
@Repository
public interface InventoryProductRepository extends BaseDao {
    boolean existsByItemName(String itemName);
    boolean existsByItemNameAndIdIsNot(String itemName,Long id);
}
