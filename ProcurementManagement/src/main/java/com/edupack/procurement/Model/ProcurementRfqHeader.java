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
@Table(name = "procurement_rfq_header")
@Getter
@Setter
public class ProcurementRfqHeader extends BaseEntity {

    @Column(name = "rfq_number", nullable = false, unique = true, length = 64)
    private String rfqNumber;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "category", length = 80)
    private String category;

    @Column(name = "status", length = 32)
    private String status = "OPEN";

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stage_id")
    private ProcurementRfqStage stage;

    @Column(name = "egp_status", length = 32)
    private String egpStatus = "NOT_PUSHED";

    @Column(name = "egp_reference", length = 120)
    private String egpReference;

    @Column(name = "egp_pushed_date")
    private LocalDate egpPushedDate;

    @Column(name = "egp_response_message", length = 1000)
    private String egpResponseMessage;
}
