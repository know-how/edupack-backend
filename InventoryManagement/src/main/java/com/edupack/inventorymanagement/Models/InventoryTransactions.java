package com.edupack.inventorymanagement.Models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.inventorymanagement.Models.enums.InventoryTransactionType;
import com.edupack.inventorymanagement.services.commands.CreateStockTransaction;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.Models
 * @Date 09/10/2023
 */
@Entity
@Getter
@Setter
public class InventoryTransactions extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private InventoryTransactionType transactionType;

    @OneToOne
    private InventoryProduct product;

    private Integer quantity;

    @OneToOne
    private InventoryWarehouse warehouse;

//    private Supplier supplier;

    @OneToOne
    private InventoryCustomer customer;

    @OneToOne
    private InventoryPurchaseOrder purchaseOrderReference;

    @OneToOne
    private InventorySalesOrder salesOrderReference;

    private Double costPrice;
    private Double totalValue;

    public static InventoryTransactions fromCommand(CreateStockTransaction createStockTransaction){
        if(createStockTransaction == null){
            return null;
        }
        InventoryTransactions inventoryTransactions=new InventoryTransactions();
        inventoryTransactions.update(createStockTransaction);
        return inventoryTransactions;
    }

    public void update(CreateStockTransaction updateStockTransaction){
        this.setCostPrice(updateStockTransaction.getCostPrice());
        this.setTotalValue(updateStockTransaction.getTotalValue());
    }
}
