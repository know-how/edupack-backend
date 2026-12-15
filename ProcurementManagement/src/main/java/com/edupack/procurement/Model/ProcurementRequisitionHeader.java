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
@Table(name = "procurement_requisition_header")
@Getter
@Setter
public class ProcurementRequisitionHeader extends BaseEntity {

    @Column(name = "requisition_date", nullable = false)
    private LocalDate requisitionDate;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "requester", length = 120)
    private String requester;

    @Column(name = "status", length = 32)
    private String status = "PENDING";

    @Column(name = "notes", length = 500)
    private String notes;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stage_id")
    private ProcurementRequisitionStage stage;

    @Column(name = "budget_id")
    private Long budgetId;
}
