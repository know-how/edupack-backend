package com.edupack.supplier.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.supplier.Services.commands.CreateSupplierDocumentType;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Models
 * @Date 16/8/2023
 */
@Entity
@Getter
@Setter
public class SupplierDocumentType extends BaseEntity {
    /* Created by knowhow on 16/8/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Boolean mandatory;

    public static SupplierDocumentType fromCommand(CreateSupplierDocumentType createSupplierDocumentType){
        if(createSupplierDocumentType == null){
            return null;
        }

        SupplierDocumentType supplierDocumentType = new SupplierDocumentType();
        supplierDocumentType.update(createSupplierDocumentType);
        return supplierDocumentType;
    }

    public void update(CreateSupplierDocumentType updateSupplierDocumentType){
        this.setName(updateSupplierDocumentType.getName());
    }

}
 