package com.edupack.inventorymanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.inventorymanagement.services.commands.CreatePurchaseOrder;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;
import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.Models
 * @Date 09/10/2023
 */
@Entity
@Getter
@Setter
public class InventoryPurchaseOrder extends BaseEntity{


    private String purchaseOrderNumber;
    private String supplierCode;
    private String supplierName;
    private LocalDate orderDate;
    private LocalDate expectedDeliveryDate;
    private String status;

    @OneToMany
    private List<InventoryProduct> orderedItems;

    public static InventoryPurchaseOrder fromCommand(CreatePurchaseOrder createPurchaseOrder){
        if(createPurchaseOrder == null){
            return null;
        }

        InventoryPurchaseOrder inventoryPurchaseOrder = new InventoryPurchaseOrder();
        inventoryPurchaseOrder.update(createPurchaseOrder);
        return inventoryPurchaseOrder;
    }

    public void update(CreatePurchaseOrder updatePurchaseOrder){
        this.setPurchaseOrderNumber(updatePurchaseOrder.getPurchaseOrderNumber());
        this.setSupplierCode(updatePurchaseOrder.getSupplierCode());
        this.setSupplierName(updatePurchaseOrder.getSupplierName());
        this.setExpectedDeliveryDate(updatePurchaseOrder.getExpectedDeliveryDate());
        this.setOrderDate(updatePurchaseOrder.getOrderDate());
        this.setStatus(updatePurchaseOrder.getStatus());
    }
}
