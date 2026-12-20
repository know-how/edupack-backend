package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "procurement_comparative_schedule")
@Getter
@Setter
public class ProcurementComparativeSchedule extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rfq_id")
    private ProcurementRfqHeader header;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rfq_line_id")
    private ProcurementRfqLine rfqLine;

    @Column(name = "requisition_line_id")
    private Long requisitionLineId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "supplier_id")
    private ProcurementSupplier supplier;

    @Column(name = "amount_quoted", precision = 19, scale = 4)
    private BigDecimal amountQuoted;

    @Column(name = "tax", length = 32)
    private String tax;

    @Column(name = "payment_terms", length = 120)
    private String paymentTerms;

    @Column(name = "quote_validity", length = 120)
    private String quoteValidity;

    @Column(name = "delivery_period", length = 120)
    private String deliveryPeriod;

    @Column(name = "has_vat", length = 8)
    private String hasVat;

    @Column(name = "has_praz", length = 8)
    private String hasPraz;

    @Column(name = "has_tax", length = 8)
    private String hasTax;

    @Column(name = "has_specs", length = 8)
    private String hasSpecs;

    @Column(name = "status", length = 32)
    private String status = "ACTIVE";

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requisition_line_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ProcurementRequisitionLine requisitionLine;

    @JsonProperty("requisitionLine")
    public Map<String, Object> requisitionLineSummary() {
        if (requisitionLine == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", requisitionLine.getId());
        map.put("itemSpecification", requisitionLine.getItemSpecification());
        map.put("quantity", requisitionLine.getQuantity());
        map.put("unitCost", requisitionLine.getUnitCost());
        map.put("status", requisitionLine.getStatus());
        map.put("label", requisitionLine.getItemSpecification());
        return map;
    }
}
