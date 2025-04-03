package com.edupack.inventorymanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.inventorymanagement.services.commands.CreateCustomer;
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
 * @Date 09/10/2023
 */
@Entity
@Getter
@Setter
public class InventoryCustomer extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerCode;
    private String customerName;
    private String contactPerson;
    private String contactNumber;
    private String emailAddress;
    private String billingAddress;
    private String shippingAddress;

    public static InventoryCustomer fromCommand(CreateCustomer createCustomer){
        if (createCustomer == null){
            return null;
        }
        InventoryCustomer inventoryCustomer = new InventoryCustomer();
        inventoryCustomer.update(createCustomer);
        return inventoryCustomer;
    }

    public void update(CreateCustomer updateCustomer){
        this.setCustomerCode(updateCustomer.getCustomerCode());
        this.setCustomerName(updateCustomer.getCustomerName());
        this.setBillingAddress(updateCustomer.getBillingAddress());
        this.setContactNumber(updateCustomer.getContactNumber());
        this.setEmailAddress(updateCustomer.getEmailAddress());
        this.setShippingAddress(updateCustomer.getShippingAddress());
        this.setContactPerson(updateCustomer.getContactPerson());

    }
}
