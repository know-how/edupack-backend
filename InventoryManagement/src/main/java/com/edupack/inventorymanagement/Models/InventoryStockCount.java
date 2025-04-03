package com.edupack.inventorymanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.inventorymanagement.services.commands.CreateStockCount;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;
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
public class InventoryStockCount extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate countDate;

    @OneToOne
    private InventoryWarehouse warehouse;

    @OneToOne
    private InventoryProduct product;

    private Integer physicalCountQuantity;
    private Integer systemCountQuantity;
    private Integer discrepancy;

    public static InventoryStockCount fromCommand(CreateStockCount createStockCount){
        if (createStockCount == null){
            return null;
        }
        InventoryStockCount inventoryStockCount = new InventoryStockCount();
        inventoryStockCount.update(createStockCount);
        return inventoryStockCount;
    }

    public void update(CreateStockCount updateStockCount){
        this.setCountDate(updateStockCount.getCountDate());
        this.setDiscrepancy(updateStockCount.getDiscrepancy());
        this.setPhysicalCountQuantity(updateStockCount.getPhysicalCountQuantity());
        this.setSystemCountQuantity(updateStockCount.getSystemCountQuantity());
    }
}
