package com.edupack.inventorymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.inventorymanagement.Models.InventoryCustomer;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.Repositories
 * @Date 09/10/2023
 */
@Repository
public interface InventoryCustomerRepository extends BaseDao<InventoryCustomer> {
    boolean existsByCustomerCode(String customerCode);
    boolean existsByCustomerCodeAndIdIsNot(String customerCode, Long id);
}
