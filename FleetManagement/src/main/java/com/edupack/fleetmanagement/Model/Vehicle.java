package com.edupack.fleetmanagement.Model;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.Model.AssetLocation;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financialcore.Model.CostCenter;
import com.edupack.parameters.campus.Models.Campus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Fleet vehicle master data. Maps the Flyway V8 {@code vehicle} table.
 * Status / type / fuel values are constrained by DB CHECK constraints
 * (V8__fleet_management.sql) and validated on the service layer.
 *
 * Each vehicle is linked to the fixed-asset register ({@code asset_id}) so
 * depreciation, transfers and disposals are driven by Asset Management.
 */
@Entity
@Table(name = "vehicle",
        uniqueConstraints = @UniqueConstraint(name = "uk_vehicle_registration", columnNames = "registration_number"))
@Data
@EqualsAndHashCode(callSuper = true)
public class Vehicle extends BaseEntity {

    @Column(name = "registration_number", nullable = false, length = 30)
    private String registrationNumber;

    @Column(nullable = false, length = 60)
    private String make;

    @Column(nullable = false, length = 60)
    private String model;

    @Column(name = "model_year")
    private Integer modelYear;

    @Column(length = 30)
    private String color;

    @Column(name = "vehicle_type", nullable = false, length = 20)
    private String vehicleType = "SEDAN";

    @Column(name = "fuel_type", nullable = false, length = 20)
    private String fuelType = "PETROL";

    @Column
    private Integer capacity = 4;

    @Column(name = "current_mileage")
    private Double currentMileage = 0.0;

    @Column(name = "insurance_expiry")
    private LocalDate insuranceExpiry;

    @Column(name = "license_expiry")
    private LocalDate licenseExpiry;

    @Column(nullable = false, length = 20)
    private String status = "AVAILABLE";

    @Column(name = "assigned_driver", length = 120)
    private String assignedDriver;

    @Column(length = 500)
    private String notes;

    // ---- Fixed-asset register link ---------------------------------------------

    @Column(name = "asset_id")
    private Long assetId;

    @Column(name = "campus_id")
    private Long campusId;

    @Column(name = "location_id")
    private Long locationId;

    @Column(name = "cost_center_id")
    private Long costCenterId;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "fund_source", length = 32)
    private String fundSource;

    @Transient
    private String assetNumber;

    @Transient
    private String assetStatus;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Asset asset;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campus_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Campus campus;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private AssetLocation location;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_center_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private CostCenter costCenter;

    @JsonProperty("asset")
    public Map<String, Object> assetSummary() {
        if (asset == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", asset.getId());
        map.put("assetNumber", asset.getAssetNumber());
        map.put("name", asset.getAssetName());
        map.put("status", asset.getStatus());
        map.put("label", asset.getAssetNumber() + " - " + asset.getAssetName());
        return map;
    }

    @JsonProperty("campus")
    public Map<String, Object> campusSummary() {
        if (campus == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", campus.getId());
        map.put("name", campus.getName());
        map.put("code", campus.getCode());
        map.put("label", campus.getName() + " (" + campus.getCode() + ")");
        return map;
    }

    @JsonProperty("location")
    public Map<String, Object> locationSummary() {
        if (location == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", location.getId());
        map.put("name", location.getLocationName());
        map.put("label", location.getLocationName());
        return map;
    }

    @JsonProperty("costCenter")
    public Map<String, Object> costCenterSummary() {
        if (costCenter == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", costCenter.getId());
        map.put("code", costCenter.getCode());
        map.put("name", costCenter.getName());
        map.put("label", costCenter.getCode() + " - " + costCenter.getName());
        return map;
    }
}
