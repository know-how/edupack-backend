package com.edupack.inventorymanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.inventorymanagement.services.commands.CreateProduct;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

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
public class InventoryProduct extends BaseEntity{


    private String itemName;
    private String itemCode;

    private String description;

//    Unit of Measure
//    Cost Price
//    Selling Price
//    Reorder Level/Point
//    Lead Time
//    Supplier/Manufacturer

    private Integer reorderLevel;

    @jakarta.persistence.Column(precision = 19, scale = 4)
    private BigDecimal costPrice;

    public static InventoryProduct fromCommand(CreateProduct createProduct){
        if (createProduct == null){
            return null;
        }
        InventoryProduct inventoryProduct = new InventoryProduct();
        inventoryProduct.update(createProduct);
        return inventoryProduct;
    }

    public void update(CreateProduct updateProduct){
        this.setDescription(updateProduct.getDescription());
        this.setCostPrice(updateProduct.getCostPrice());
        this.setItemName(updateProduct.getItemName());
        this.setItemCode(updateProduct.getItemCode());
        this.setReorderLevel(updateProduct.getReorderLevel());
    }
}
