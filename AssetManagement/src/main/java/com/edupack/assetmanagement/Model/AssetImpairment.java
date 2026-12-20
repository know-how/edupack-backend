package com.edupack.assetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financialcore.Model.CostCenter;
import com.edupack.financialcore.Model.JournalEntry;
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
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "asset_impairment")
@Getter
@Setter
public class AssetImpairment extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "impairment_date", nullable = false)
    private LocalDate impairmentDate;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(length = 500)
    private String reason;

    @Column(name = "carrying_before", precision = 19, scale = 4)
    private BigDecimal carryingBefore;

    @Column(name = "carrying_after", precision = 19, scale = 4)
    private BigDecimal carryingAfter;

    @Column(name = "campus_id")
    private Long campusId;

    @Column(name = "cost_center_id")
    private Long costCenterId;

    @Column(name = "journal_entry_id")
    private Long journalEntryId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campus_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Campus campus;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_center_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private CostCenter costCenter;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JournalEntry journalEntry;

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

    @JsonProperty("journalEntry")
    public Map<String, Object> journalEntrySummary() {
        if (journalEntry == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", journalEntry.getId());
        map.put("entryNumber", journalEntry.getEntryNumber());
        map.put("status", journalEntry.getStatus());
        map.put("entryDate", journalEntry.getEntryDate());
        map.put("label", journalEntry.getEntryNumber());
        return map;
    }
}
