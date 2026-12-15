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
@Table(name = "procurement_rfq_response")
@Getter
@Setter
public class ProcurementRfqResponse extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "rfq_id", nullable = false)
    private ProcurementRfqHeader header;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private ProcurementSupplier supplier;

    @Column(name = "quote_url", length = 1000)
    private String quoteUrl;

    @Column(name = "date_received")
    private LocalDate dateReceived;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "status", length = 32)
    private String status = "ACTIVE";
}
