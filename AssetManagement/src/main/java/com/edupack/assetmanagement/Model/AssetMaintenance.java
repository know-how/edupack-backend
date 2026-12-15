package com.edupack.assetmanagement.Model;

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
import java.time.LocalDate;

@Entity
@Table(name = "asset_maintenance")
@Getter
@Setter
public class AssetMaintenance extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "type", length = 32)
    private String type;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "date_maintained")
    private LocalDate dateMaintained;

    @Column(name = "maintained_by", length = 120)
    private String maintainedBy;

    @Column(name = "cost", precision = 19, scale = 4)
    private BigDecimal cost;
}
