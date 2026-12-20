package com.edupack.fleetmanagement.Model;

import com.edupack.assetmanagement.Model.AssetMaintenance;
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
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Vehicle operating expense. Maps the {@code vehicle_expense} table.
 * Expenses of asset-linked vehicles are posted to the asset ledger
 * (expensed or capitalised).
 */
@Entity
@Table(name = "vehicle_expense")
@Data
@EqualsAndHashCode(callSuper = true)
public class VehicleExpense extends BaseEntity {

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "last_closing_mileage")
    private Double lastClosingMileage;

    @Column(name = "expense_type", length = 50)
    private String expenseType;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "expense_cost", precision = 19, scale = 4)
    private BigDecimal expenseCost;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "capitalized")
    private Boolean capitalized = false;

    @Column(name = "budget_id")
    private Long budgetId;

    @Column(name = "journal_entry_id")
    private Long journalEntryId;

    @Column(name = "asset_maintenance_id")
    private Long assetMaintenanceId;

    @Column(name = "credit_account_number", length = 20)
    private String creditAccountNumber;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FinanceBudget budget;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JournalEntry journalEntry;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_maintenance_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private AssetMaintenance assetMaintenance;

    @JsonProperty("budget")
    public Map<String, Object> budgetSummary() {
        if (budget == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", budget.getId());
        map.put("name", budget.getName());
        map.put("accountNumber", budget.getAccountNumber());
        map.put("label", budget.getName());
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

    @JsonProperty("assetMaintenance")
    public Map<String, Object> assetMaintenanceSummary() {
        if (assetMaintenance == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", assetMaintenance.getId());
        map.put("type", assetMaintenance.getType());
        map.put("dateMaintained", assetMaintenance.getDateMaintained());
        map.put("cost", assetMaintenance.getCost());
        map.put("label", assetMaintenance.getType() + " (" + assetMaintenance.getDateMaintained() + ")");
        return map;
    }
}
