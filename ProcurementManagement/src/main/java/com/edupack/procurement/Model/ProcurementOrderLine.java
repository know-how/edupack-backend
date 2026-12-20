package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "procurement_order_line")
@Getter
@Setter
public class ProcurementOrderLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private ProcurementOrderHeader header;

    @Column(name = "requisition_line_id")
    private Long requisitionLineId;

    @Column(name = "unit_cost", precision = 19, scale = 4)
    private BigDecimal unitCost;

    @Column(name = "quantity", precision = 19, scale = 4)
    private BigDecimal quantity;

    @Column(name = "total_cost", precision = 19, scale = 4)
    private BigDecimal totalCost;

    @Column(name = "tax_amount", precision = 19, scale = 4)
    private BigDecimal taxAmount;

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
        map.put("totalCost", requisitionLine.getTotalCost());
        map.put("status", requisitionLine.getStatus());
        map.put("label", requisitionLine.getItemSpecification());
        return map;
    }
}
