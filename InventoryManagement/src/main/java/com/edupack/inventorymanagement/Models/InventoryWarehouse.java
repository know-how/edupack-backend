package com.edupack.inventorymanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.inventorymanagement.services.commands.CreateWarehouse;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.Models
 * @Date 06/10/2023
 */
@Entity
@Getter
@Setter
public class InventoryWarehouse extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String name;
    private String location;

    public static InventoryWarehouse fromCommand(CreateWarehouse createWarehouse){
        if (createWarehouse == null){
            return null;
        }
        InventoryWarehouse inventoryWarehouse = new InventoryWarehouse();
        inventoryWarehouse.update(createWarehouse);
        return inventoryWarehouse;
    }

    public void update(CreateWarehouse updateWarehouse){
        this.setName(updateWarehouse.getName());
        this.setCode(updateWarehouse.getCode());
        this.setLocation(updateWarehouse.getLocation());
    }
}
