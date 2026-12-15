package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "procurement_budget_allocation")
@Getter
@Setter
public class ProcurementBudgetAllocation extends BaseEntity {

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "requisition_line_id")
    private Long requisitionLineId;

    @Column(name = "credit", precision = 19, scale = 4)
    private BigDecimal credit;

    @Column(name = "debit", precision = 19, scale = 4)
    private BigDecimal debit;

    @Column(name = "allocated_by", length = 120)
    private String allocatedBy;
}
