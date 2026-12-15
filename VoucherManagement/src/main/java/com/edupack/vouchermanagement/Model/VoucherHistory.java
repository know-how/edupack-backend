package com.edupack.vouchermanagement.Model;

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
@Table(name = "voucher_history")
@Getter
@Setter
public class VoucherHistory extends ApprovalStageHistory {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "voucher_id", nullable = false)
    private Voucher voucher;

    @Column(name = "approver", length = 120)
    private String approver;

    @Column(name = "stage_id")
    private Long stageId;

    @Column(name = "action_date")
    private LocalDate actionDate;
}
