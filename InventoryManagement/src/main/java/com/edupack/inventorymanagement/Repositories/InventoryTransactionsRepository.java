package com.edupack.inventorymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.inventorymanagement.Models.InventoryTransaction;
import com.edupack.inventorymanagement.Models.enums.InventoryTransactionType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.Repositories
 * @Date 09/10/2023
 */
@Repository
public interface InventoryTransactionsRepository extends BaseDao<InventoryTransaction> {
    Page<InventoryTransaction> findByProduct_Id(Long productId, Pageable pageable);

    /**
     * Net on-hand quantity for a product across all warehouses. Purchases and
     * positive adjustments increase stock, sales and negative adjustments
     * decrease it. Transfers move stock between warehouses but do not change
     * the total quantity held.
     */
    @Query("""
            select sum(case
                when t.transactionType = :purchase then t.quantity
                when t.transactionType = :sale then -t.quantity
                when t.transactionType = :adjustment then t.quantity
                when t.transactionType = :transfer then 0
                else 0 end)
            from InventoryTransaction t
            where t.product.id = :productId
              and t.deleted = false
            """)
    Long sumNetQuantityByProduct(@Param("productId") Long productId,
            @Param("purchase") InventoryTransactionType purchase,
            @Param("sale") InventoryTransactionType sale,
            @Param("adjustment") InventoryTransactionType adjustment,
            @Param("transfer") InventoryTransactionType transfer);

    /**
     * Net on-hand quantity for a product in a single warehouse. A TRANSFER row
     * removes stock from {@code warehouse} and adds it to {@code destWarehouse}.
     */
    @Query("""
            select sum(case
                when t.transactionType = :purchase and t.warehouse.id = :warehouseId then t.quantity
                when t.transactionType = :sale and t.warehouse.id = :warehouseId then -t.quantity
                when t.transactionType = :adjustment and t.warehouse.id = :warehouseId then t.quantity
                when t.transactionType = :transfer and t.warehouse.id = :warehouseId then -t.quantity
                when t.transactionType = :transfer and t.destWarehouse.id = :warehouseId then t.quantity
                else 0 end)
            from InventoryTransaction t
            where t.product.id = :productId
              and t.deleted = false
            """)
    Long sumNetQuantityByProductAndWarehouse(@Param("productId") Long productId,
            @Param("warehouseId") Long warehouseId,
            @Param("purchase") InventoryTransactionType purchase,
            @Param("sale") InventoryTransactionType sale,
            @Param("adjustment") InventoryTransactionType adjustment,
            @Param("transfer") InventoryTransactionType transfer);

    @Query("""
            select t.product.id, sum(case
                when t.transactionType = :purchase then t.quantity
                when t.transactionType = :sale then -t.quantity
                when t.transactionType = :adjustment then t.quantity
                when t.transactionType = :transfer then 0
                else 0 end)
            from InventoryTransaction t
            where t.deleted = false
            group by t.product.id
            """)
    List<Object[]> sumNetQuantityGroupedByProduct(@Param("purchase") InventoryTransactionType purchase,
            @Param("sale") InventoryTransactionType sale,
            @Param("adjustment") InventoryTransactionType adjustment,
            @Param("transfer") InventoryTransactionType transfer);
}
