package com.edupack.supplier.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.commons.service.UserSource;
import com.edupack.supplier.Services.commands.CreateSupplier;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Models
 * @Date 30/7/2023
 */
@Entity
@Getter
@Setter
public class Supplier extends BaseEntity implements UserSource {
    /* Created by knowhow on 30/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String phoneNumber;
    private String email;
    private String address;
    private Boolean status;

    public static  Supplier fromCommand(CreateSupplier createSupplier){
        if(createSupplier == null){
            return null;
        }

        Supplier supplier = new Supplier();
        supplier.update(createSupplier);
        return supplier;
    }

    public void update(CreateSupplier updateSupplier){
        this.setName(updateSupplier.getName());
        this.setPhoneNumber(updateSupplier.getPhoneNumber());
        this.setEmail(updateSupplier.getEmail());
        this.setAddress(updateSupplier.getAddress());
        this.setStatus(true);
    }

    @Override
    @Transient
    public Long getId() {
        return this.id; // Assuming the ID is already here
    }

    @Override
    @Transient
    public String getEmailForUserAccount() {
        return this.getEmail();
    }

    @Override
    @Transient
    public String getFullNameForUserAccount() {
        return this.getName();
    }

    @Override
    @Transient
    public String getUserSourceType() {
        return "SUPPLIER";
    }
}
 