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

import java.math.BigDecimal;

@Entity
@Table(name = "procurement_rfq_line")
@Getter
@Setter
public class ProcurementRfqLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "rfq_id", nullable = false)
    private ProcurementRfqHeader header;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "requisition_line_id", nullable = false)
    private ProcurementRequisitionLine requisitionLine;

    @Column(name = "unit_cost", precision = 19, scale = 4)
    private BigDecimal unitCost;

    @Column(name = "quantity", precision = 19, scale = 4)
    private BigDecimal quantity;

    @Column(name = "total_cost", precision = 19, scale = 4)
    private BigDecimal totalCost;

    @Column(name = "status", length = 32)
    private String status = "ACTIVE";

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "initial_supplier_id")
    private ProcurementSupplier initialSupplier;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "final_supplier_id")
    private ProcurementSupplier finalSupplier;

    @Column(name = "comments", length = 500)
    private String comments;

    @Column(name = "supervisor_comments", length = 500)
    private String supervisorComments;
}
