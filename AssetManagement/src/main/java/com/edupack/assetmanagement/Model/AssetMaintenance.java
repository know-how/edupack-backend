package com.edupack.assetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financialcore.Model.FinanceBudget;
import com.edupack.financialcore.Model.JournalEntry;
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

    @Column(name = "capitalized")
    private Boolean capitalized = false;

    @Column(name = "journal_entry_id")
    private Long journalEntryId;

    @Column(name = "budget_id")
    private Long budgetId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JournalEntry journalEntry;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FinanceBudget budget;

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

    @JsonProperty("budget")
    public Map<String, Object> budgetSummary() {
        if (budget == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", budget.getId());
        map.put("name", budget.getName());
        map.put("accountNumber", budget.getAccountNumber());
        map.put("budgetType", budget.getBudgetType());
        map.put("label", budget.getName());
        return map;
    }
}
