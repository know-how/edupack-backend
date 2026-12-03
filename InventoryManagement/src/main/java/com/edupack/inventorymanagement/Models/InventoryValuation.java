package com.edupack.inventorymanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.inventorymanagement.services.commands.CreateInventoryValuation;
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
public class InventoryValuation extends BaseEntity {


    @OneToOne
    private InventoryProduct product;
    private String itemDescription;
    private Integer quantityOnHand;
    @Column(precision = 19, scale = 4)
    private BigDecimal costPrice;
    @Column(precision = 19, scale = 4)
    private BigDecimal totalValue;

    public static InventoryValuation fromCommand(CreateInventoryValuation createInventoryValuation){
        if (createInventoryValuation == null){
            return null;
        }
        InventoryValuation inventoryValuation=new InventoryValuation();
        inventoryValuation.update(createInventoryValuation);
        return inventoryValuation;
    }
    public void update(CreateInventoryValuation updateInventoryValuation){
        this.setItemDescription(updateInventoryValuation.getItemDescription());
        this.setCostPrice(updateInventoryValuation.getCostPrice());
        this.setQuantityOnHand(updateInventoryValuation.getQuantityOnHand());
        this.setTotalValue(updateInventoryValuation.getTotalValue());
    }
}
