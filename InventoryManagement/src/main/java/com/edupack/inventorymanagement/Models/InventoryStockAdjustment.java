package com.edupack.inventorymanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.inventorymanagement.Models.enums.AdjumentType;
import com.edupack.inventorymanagement.Models.enums.AdjumentTypeConverter;
import com.edupack.inventorymanagement.services.commands.CreateStockAdjustment;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.Models
 * @Date 09/10/2023
 */
@Entity
@Getter
@Setter
public class InventoryStockAdjustment extends BaseEntity {


    @Convert(converter = AdjumentTypeConverter.class)
    private AdjumentType adjustmentType;

    @OneToOne
    private InventoryWarehouse warehouse;

    @OneToOne
    private InventoryProduct product;

    private Integer quantityAdjustment;
    private String reason;

    public static InventoryStockAdjustment fromCommand(CreateStockAdjustment createStockAdjustment){
        if (createStockAdjustment == null){
            return null;
        }
        InventoryStockAdjustment inventoryStockAdjustment= new InventoryStockAdjustment();
        inventoryStockAdjustment.update(createStockAdjustment);
        return inventoryStockAdjustment;
    }

    public void update(CreateStockAdjustment updateStockAdjustment){
        this.setReason(updateStockAdjustment.getReason());
        this.setQuantityAdjustment(updateStockAdjustment.getQuantityAdjustment());
        this.setAdjustmentType(updateStockAdjustment.getAdjustmentType());
    }
}
