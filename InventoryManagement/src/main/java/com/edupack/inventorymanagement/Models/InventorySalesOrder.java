package com.edupack.inventorymanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.inventorymanagement.Models.enums.Status;
import com.edupack.inventorymanagement.services.commands.CreateSalesOrder;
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
@Setter
@Getter
public class InventorySalesOrder extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String salesOrderNumber;

    @OneToOne
    private InventoryCustomer customer;


    private LocalDate orderDate;
    private LocalDate expectedShippingDate;

    @Enumerated(EnumType.STRING)
    private Status status;

    @OneToMany
    private List<InventoryProduct> orderedItems;

    public static InventorySalesOrder fromCommand(CreateSalesOrder createSalesOrder){
        if(createSalesOrder == null){
            return null;
        }
        InventorySalesOrder inventorySalesOrder = new InventorySalesOrder();
        inventorySalesOrder.update(createSalesOrder);
        return inventorySalesOrder;
    }

    public void update(CreateSalesOrder updateSalesOrder){
        this.setSalesOrderNumber(updateSalesOrder.getSalesOrderNumber());
        this.setExpectedShippingDate(updateSalesOrder.getExpectedShippingDate());
        this.setOrderDate(updateSalesOrder.getOrderDate());
        this.setStatus(updateSalesOrder.getStatus());
    }
}
