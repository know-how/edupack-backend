package com.edupack.propertymanagement.Model;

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
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "property_detail")
@Getter
@Setter
public class PropertyDetail extends BaseEntity {

    @Column(name = "account_number", nullable = false, unique = true, length = 64)
    private String accountNumber;

    @Column(name = "house_number", length = 64)
    private String houseNumber;

    @Column(name = "stand_number", length = 64)
    private String standNumber;

    @Column(name = "stand_size")
    private Double standSize;

    @Column(name = "establishment_year")
    private Integer establishmentYear;

    @Column(name = "property_value", precision = 19, scale = 2)
    private BigDecimal propertyValue;

    @Column(name = "ownership_type", length = 64)
    private String ownershipType;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "water_connection")
    private Boolean waterConnection;

    @Column(name = "sewer_connection")
    private Boolean sewerConnection;

    @Column(name = "meter_number")
    private Long meterNumber;

    @Column(name = "meter_status", length = 64)
    private String meterStatus;

    @Column(name = "file_number", unique = true, length = 64)
    private String fileNumber;

    @Column(name = "file_barcode", unique = true, length = 64)
    private String fileBarcode;
    // ---- Fixed-asset register linkage -----------------------------------------

    public static final String TYPE_LAND = "LAND";
    public static final String TYPE_BUILDING = "BUILDING";
    public static final String TYPE_INFRASTRUCTURE = "INFRASTRUCTURE";
    public static final String TYPE_OTHER = "OTHER";
    public static final String STATUS_IN_USE = "IN_USE";
    public static final String STATUS_UNDER_CONSTRUCTION = "UNDER_CONSTRUCTION";
    public static final String STATUS_DISPOSED = "DISPOSED";
    public static final String STATUS_HELD_FOR_SALE = "HELD_FOR_SALE";

    @Column(name = "asset_id")
    private Long assetId;

    @Column(name = "property_type", length = 32)
    private String propertyType = TYPE_BUILDING;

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

    @Column(name = "status", length = 32)
    private String status = STATUS_IN_USE;

    @jakarta.persistence.Transient
    private String assetNumber;

    @jakarta.persistence.Transient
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