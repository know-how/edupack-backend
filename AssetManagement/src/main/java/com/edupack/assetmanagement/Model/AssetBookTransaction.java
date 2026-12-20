package com.edupack.assetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financialcore.Model.CostCenter;
import com.edupack.financialcore.Model.FiscalYear;
import com.edupack.financialcore.Model.JournalEntry;
import com.edupack.parameters.campus.Models.Campus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Audit link between a physical asset lifecycle event and its general-ledger
 * journal entry (asset sub-ledger vs GL alignment).
 */
@Entity
@Table(name = "asset_book_transaction")
@Getter
@Setter
public class AssetBookTransaction extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "event_type", nullable = false, length = 32)
    private String eventType;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "fiscal_year_id")
    private Long fiscalYearId;

    @Column(name = "journal_entry_id")
    private Long journalEntryId;

    @Column(name = "campus_id")
    private Long campusId;

    @Column(name = "cost_center_id")
    private Long costCenterId;

    @Column(name = "source_reference", length = 120)
    private String sourceReference;

    @Column(length = 500)
    private String description;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fiscal_year_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FiscalYear fiscalYear;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JournalEntry journalEntry;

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

    @JsonProperty("fiscalYear")
    public Map<String, Object> fiscalYearSummary() {
        if (fiscalYear == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", fiscalYear.getId());
        map.put("yearName", fiscalYear.getYearName());
        map.put("status", fiscalYear.getStatus());
        map.put("label", fiscalYear.getYearName());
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
}
