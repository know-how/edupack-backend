package com.edupack.assetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financialcore.Model.CostCenter;
import com.edupack.financialcore.Model.FinanceBudget;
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

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "campus_id")
    private Campus campus;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cost_center_id")
    private CostCenter costCenter;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "fund_source", length = 32)
    private String fundSource;

    @Column(name = "custodian", length = 255)
    private String custodian;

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

    // ---- Financial book fields -------------------------------------------------

    @Column(name = "acquisition_cost", precision = 19, scale = 4)
    private BigDecimal acquisitionCost = BigDecimal.ZERO;

    @Column(name = "accumulated_depreciation", precision = 19, scale = 4)
    private BigDecimal accumulatedDepreciation = BigDecimal.ZERO;

    @Column(name = "impairment_amount", precision = 19, scale = 4)
    private BigDecimal impairmentAmount = BigDecimal.ZERO;

    @Column(name = "residual_value", precision = 19, scale = 4)
    private BigDecimal residualValue = BigDecimal.ZERO;

    @Column(name = "useful_life_months")
    private Integer usefulLifeMonths = 60;

    @Column(name = "depreciation_method", length = 32)
    private String depreciationMethod = "STRAIGHT_LINE";

    @Column(name = "depreciation_start_date")
    private LocalDate depreciationStartDate;

    @Column(name = "last_depreciation_date")
    private LocalDate lastDepreciationDate;

    @Column(name = "in_service_date")
    private LocalDate inServiceDate;

    @Column(name = "disposal_date")
    private LocalDate disposalDate;

    @Column(name = "capitalized")
    private Boolean capitalized = false;

    @Column(name = "budget_id")
    private Long budgetId;

    @Column(name = "parent_asset_id")
    private Long parentAssetId;

    @Column(name = "construction_in_progress")
    private Boolean constructionInProgress = false;

    @Column(name = "commission_date")
    private LocalDate commissionDate;

    @Column(name = "acquisition_journal_entry_id")
    private Long acquisitionJournalEntryId;

    @Column(name = "disposal_journal_entry_id")
    private Long disposalJournalEntryId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FinanceBudget budget;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_asset_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Asset parentAsset;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acquisition_journal_entry_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JournalEntry acquisitionJournalEntry;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disposal_journal_entry_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JournalEntry disposalJournalEntry;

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

    @JsonProperty("parentAsset")
    public Map<String, Object> parentAssetSummary() {
        if (parentAsset == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", parentAsset.getId());
        map.put("assetNumber", parentAsset.getAssetNumber());
        map.put("name", parentAsset.getAssetName());
        map.put("label", parentAsset.getAssetNumber() + " - " + parentAsset.getAssetName());
        return map;
    }

    @JsonProperty("acquisitionJournalEntry")
    public Map<String, Object> acquisitionJournalEntrySummary() {
        return journalSummary(acquisitionJournalEntry);
    }

    @JsonProperty("disposalJournalEntry")
    public Map<String, Object> disposalJournalEntrySummary() {
        return journalSummary(disposalJournalEntry);
    }

    private Map<String, Object> journalSummary(JournalEntry entry) {
        if (entry == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", entry.getId());
        map.put("entryNumber", entry.getEntryNumber());
        map.put("status", entry.getStatus());
        map.put("entryDate", entry.getEntryDate());
        map.put("label", entry.getEntryNumber());
        return map;
    }

    public BigDecimal getNetBookValue() {
        return zero(acquisitionCost).subtract(zero(accumulatedDepreciation)).subtract(zero(impairmentAmount));
    }

    private BigDecimal zero(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }
}
