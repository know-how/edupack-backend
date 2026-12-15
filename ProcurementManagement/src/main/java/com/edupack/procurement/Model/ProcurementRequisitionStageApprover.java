package com.edupack.procurement.Model;

import com.edupack.commons.Entity.Approver;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "procurement_requisition_stage_approver")
@Getter
@Setter
public class ProcurementRequisitionStageApprover extends Approver {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private ProcurementRequisitionStage stage;
}
