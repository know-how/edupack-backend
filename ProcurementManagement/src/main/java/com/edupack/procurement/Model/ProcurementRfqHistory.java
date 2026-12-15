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
@Table(name = "procurement_rfq_history")
@Getter
@Setter
public class ProcurementRfqHistory extends ApprovalStageHistory {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "rfq_id", nullable = false)
    private ProcurementRfqHeader rfq;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stage_id")
    private ProcurementRfqStage stage;

    @Column(name = "approver", length = 120)
    private String approver;

    @Column(name = "action_date")
    private LocalDate actionDate;
}
