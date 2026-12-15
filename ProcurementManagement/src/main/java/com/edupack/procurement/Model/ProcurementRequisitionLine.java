package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financialcore.Model.VoteLine;
import com.edupack.parameters.uom.context.UnitOfMeasurement;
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
@Table(name = "procurement_requisition_line")
@Getter
@Setter
public class ProcurementRequisitionLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "header_id", nullable = false)
    private ProcurementRequisitionHeader header;

    @Column(name = "item_specification", nullable = false, length = 500)
    private String itemSpecification;

    @Column(name = "quantity", precision = 19, scale = 4)
    private BigDecimal quantity;

    @Column(name = "unit_cost", precision = 19, scale = 4)
    private BigDecimal unitCost;

    @Column(name = "total_cost", precision = 19, scale = 4)
    private BigDecimal totalCost;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "item_unit_id")
    private ProcurementItemUnit itemUnit;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "unit_of_measurement_id")
    private UnitOfMeasurement unitOfMeasure;

    @Column(name = "vote_code", length = 64)
    private String voteCode;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vote_line_id")
    private VoteLine voteLine;

    @Column(name = "status", length = 32)
    private String status = "PENDING";

    @Column(name = "priority")
    private Integer priority = 0;

    @Column(name = "comments", length = 500)
    private String comments;

    @Column(name = "attachment_path", length = 1000)
    private String attachmentPath;

    @Column(name = "fund_type", length = 80)
    private String fundType;
}
