package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.ApprovalStageHistory;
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
@Table(name = "procurement_requisition_history")
@Getter
@Setter
public class ProcurementRequisitionHistory extends ApprovalStageHistory {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "requisition_id", nullable = false)
    private ProcurementRequisitionHeader requisition;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "line_id")
    private ProcurementRequisitionLine line;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stage_id")
    private ProcurementRequisitionStage stage;

    @Column(name = "approver", length = 120)
    private String approver;

    @Column(name = "action_date")
    private LocalDate actionDate;
}
