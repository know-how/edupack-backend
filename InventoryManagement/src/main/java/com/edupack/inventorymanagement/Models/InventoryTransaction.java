package com.edupack.inventorymanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.inventorymanagement.Models.enums.InventoryTransactionType;
import com.edupack.inventorymanagement.services.commands.CreateStockTransaction;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.Models
 * @Date 09/10/2023
 */
@Entity
@Getter
@Setter
public class InventoryTransaction extends BaseEntity {


    @Enumerated(EnumType.STRING)
    private InventoryTransactionType transactionType;

    @OneToOne
    private InventoryProduct product;

    private Integer quantity;

    @OneToOne
    private InventoryWarehouse warehouse;

    @OneToOne
    private InventoryWarehouse destWarehouse;

    @OneToOne
    private InventoryPurchaseOrder purchaseOrderReference;

    @OneToOne
    private InventorySalesOrder salesOrderReference;

    @Column(precision = 19, scale = 4)
    private BigDecimal costPrice;
    @Column(precision = 19, scale = 4)
    private BigDecimal totalValue;

    public static InventoryTransaction fromCommand(CreateStockTransaction createStockTransaction){
        if(createStockTransaction == null){
            return null;
        }
        InventoryTransaction inventoryTransaction =new InventoryTransaction();
        inventoryTransaction.update(createStockTransaction);
        return inventoryTransaction;
    }

    public void update(CreateStockTransaction updateStockTransaction){
        this.setCostPrice(updateStockTransaction.getCostPrice());
        this.setTotalValue(updateStockTransaction.getTotalValue());
        this.setQuantity(updateStockTransaction.getQuantity());
        this.setTransactionType(updateStockTransaction.getTransactionType());
    }
}
