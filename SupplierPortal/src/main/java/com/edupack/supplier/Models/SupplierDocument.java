package com.edupack.supplier.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.supplier.Services.commands.CreateSupplierDocument;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Models
 * @Date 16/8/2023
 */
@Entity
@Getter
@Setter
public class SupplierDocument extends BaseEntity {
    /* Created by knowhow on 16/8/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String docUrl;

    @UpdateTimestamp
    @Column
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(timezone = "Africa/Harare", locale = "en_ZW", shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDate validUntil;

    @OneToOne
    private SupplierDocumentType documentType;

    @ManyToOne
    private Supplier supplier;

    public static SupplierDocument fromCommand(CreateSupplierDocument createSupplierDocument){
        if(createSupplierDocument == null){
            return null;
        }

        SupplierDocument supplierDocument = new SupplierDocument();
        supplierDocument.update(createSupplierDocument);
        return supplierDocument;
    }

    public void update(CreateSupplierDocument updateSupplierDocument){
        this.setDocUrl(updateSupplierDocument.getDocUrl());
        this.setValidUntil(updateSupplierDocument.getValidUntil());
    }
}
 