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
@Table(name = "asset")
@Getter
@Setter
public class Asset extends BaseEntity {

    @Column(name = "asset_number", nullable = false, unique = true, length = 64)
    private String assetNumber;

    @Column(name = "asset_name", nullable = false, length = 255)
    private String assetName;

    @Column(name = "serial_number", unique = true, length = 120)
    private String serialNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "classification_id")
    private AssetClassification classification;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "group_id")
    private AssetGroup group;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "location_id")
    private AssetLocation location;

    @Column(name = "condition", length = 32)
    private String condition;

    @Column(name = "manufacturer", length = 120)
    private String manufacturer;

    @Column(name = "model", length = 120)
    private String model;

    @Column(name = "value", precision = 19, scale = 2)
    private BigDecimal value;

    @Column(name = "date_purchased")
    private LocalDate datePurchased;

    @Column(name = "status", length = 32)
    private String status = "WORKING";

    @Column(name = "notes", length = 1000)
    private String notes;
}
