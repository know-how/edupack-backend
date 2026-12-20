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

/**
 * Cross-campus / inter-department asset transfer request.
 * Approval must precede the physical movement (effective date) and the
 * financial reallocation is posted when the transfer is executed.
 */
@Entity
@Table(name = "asset_transfer")
@Getter
@Setter
public class AssetTransfer extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_campus_id")
    private Campus fromCampus;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "to_campus_id")
    private Campus toCampus;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_location_id")
    private AssetLocation fromLocation;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "to_location_id")
    private AssetLocation toLocation;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_cost_center_id")
    private CostCenter fromCostCenter;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "to_cost_center_id")
    private CostCenter toCostCenter;

    @Column(name = "from_department_id")
    private Long fromDepartmentId;

    @Column(name = "to_department_id")
    private Long toDepartmentId;

    @Column(name = "from_fund_source", length = 32)
    private String fromFundSource;

    @Column(name = "to_fund_source", length = 32)
    private String toFundSource;

    @Column(length = 500)
    private String reason;

    @Column(name = "request_date")
    private LocalDate requestDate;

    @Column(name = "requested_by", length = 160)
    private String requestedBy;

    @Column(name = "approval_status", nullable = false, length = 24)
    private String approvalStatus = "PENDING";

    @Column(name = "approved_by", length = 160)
    private String approvedBy;

    @Column(name = "approval_date")
    private LocalDate approvalDate;

    @Column(name = "approval_reference", length = 160)
    private String approvalReference;

    @Column(name = "approval_document_path", length = 1000)
    private String approvalDocumentPath;

    @Column(name = "funding_clearance_reference", length = 160)
    private String fundingClearanceReference;

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    @Column(name = "transfer_type", length = 24)
    private String transferType;

    @Column(name = "depreciation_cutoff_date")
    private LocalDate depreciationCutoffDate;

    @Column(name = "depreciation_handling", length = 48)
    private String depreciationHandling;

    @Column(name = "current_period_depreciation", precision = 19, scale = 4)
    private BigDecimal currentPeriodDepreciation = BigDecimal.ZERO;

    @Column(name = "journal_entry_id")
    private Long journalEntryId;

    @Column(name = "completed_by", length = 160)
    private String completedBy;

    @Column(name = "completed_date")
    private LocalDate completedDate;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JournalEntry journalEntry;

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
