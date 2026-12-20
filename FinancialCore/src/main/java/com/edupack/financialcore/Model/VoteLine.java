package com.edupack.financialcore.Model;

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
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Vote line (vote code) master managed by the financial module and shared with
 * Voucher Management and Procurement.
 */
@Entity
@Table(name = "finance_vote_line",
        uniqueConstraints = @UniqueConstraint(name = "uk_fin_vote_line_code", columnNames = "vote_code"))
@Data
@EqualsAndHashCode(callSuper = true)
public class VoteLine extends BaseEntity {

    @Column(name = "vote_code", nullable = false, length = 64)
    private String voteCode;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "cost_center_id")
    private Long costCenterId;

    @Column(name = "fiscal_year_id")
    private Long fiscalYearId;

    @Column(name = "account_number", length = 20)
    private String accountNumber;

    @Column(name = "chart_vote_code", length = 64)
    private String chartVoteCode;

    @Column(length = 120)
    private String programme;

    @Column(name = "sub_programme", length = 120)
    private String subProgramme;

    @Column(length = 120)
    private String category;

    @Column(name = "sub_category", length = 120)
    private String subCategory;

    @Column(name = "budget_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal budgetAmount = BigDecimal.ZERO;

    @Column(length = 32)
    private String status = "ACTIVE";

    @Column(length = 500)
    private String notes;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_center_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private CostCenter costCenter;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fiscal_year_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FiscalYear fiscalYear;

    @JsonProperty("costCenter")
    public Map<String, Object> costCenterSummary() {
        if (costCenter == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", costCenter.getId());
        map.put("code", costCenter.getCode());
        map.put("name", costCenter.getName());
        map.put("departmentId", costCenter.getDepartmentId());
        map.put("label", costCenter.getCode() + " - " + costCenter.getName());
        return map;
    }

    @JsonProperty("fiscalYear")
    public Map<String, Object> fiscalYearSummary() {
        if (fiscalYear == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", fiscalYear.getId());
        map.put("yearName", fiscalYear.getYearName());
        map.put("status", fiscalYear.getStatus());
        map.put("startDate", fiscalYear.getStartDate());
        map.put("endDate", fiscalYear.getEndDate());
        map.put("label", fiscalYear.getYearName()
                + (fiscalYear.getStatus() == null ? "" : " (" + fiscalYear.getStatus() + ")"));
        return map;
    }
}
