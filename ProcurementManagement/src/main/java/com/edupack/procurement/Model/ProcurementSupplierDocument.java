package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "procurement_supplier_document")
@Getter
@Setter
public class ProcurementSupplierDocument extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private ProcurementSupplier supplier;

    @Column(name = "document_type", length = 120)
    private String documentType;

    @Column(name = "document_url", length = 1000)
    private String documentUrl;

    @Column(name = "valid_until")
    private LocalDate validUntil;
}
