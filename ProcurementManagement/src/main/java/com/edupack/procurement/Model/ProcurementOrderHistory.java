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

@Entity
@Table(name = "procurement_order_history")
@Getter
@Setter
public class ProcurementOrderHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private ProcurementOrderHeader header;

    @Column(name = "stage", length = 64)
    private String stage;

    @Column(name = "outcome", length = 32)
    private String outcome;

    @Column(name = "comments", length = 500)
    private String comments;

    @Column(name = "actioned_by", length = 120)
    private String actionedBy;
}
