package com.edupack.propertymanagement.Model;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.commons.jpa.Models.BaseEntity;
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
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Component of a physical property (structure, roof, HVAC, lift...) mapped to
 * its own fixed-asset record for component accounting (1 property -> N assets).
 */
@Entity
@Table(name = "property_component")
@Getter
@Setter
public class PropertyComponent extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private PropertyDetail property;

    @Column(name = "asset_id", nullable = false)
    private Long assetId;

    @Column(name = "component_name", nullable = false, length = 160)
    private String componentName;

    @Column(name = "component_type", length = 64)
    private String componentType;

    @Column(length = 500)
    private String notes;

    @Transient
    private String assetNumber;

    @Transient
    private String assetStatus;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Asset asset;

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
}
