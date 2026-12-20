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
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "finance_budget_allocation")
@Data
@EqualsAndHashCode(callSuper = true)
public class FinanceBudgetAllocation extends BaseEntity {

    @Column(name = "budget_id", nullable = false)
    private Long budgetId;

    @Column(name = "unit_type", nullable = false, length = 20)
    private String unitType;

    @Column(name = "unit_id")
    private Long unitId;

    @Column(name = "unit_name", length = 255)
    private String unitName;

    @Column(name = "unit_code", length = 64)
    private String unitCode;

    @Column(name = "parent_unit_id")
    private Long parentUnitId;

    @Column(name = "parent_unit_name", length = 255)
    private String parentUnitName;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "allocation_percent", precision = 9, scale = 4)
    private BigDecimal allocationPercent;

    @Column(length = 500)
    private String notes;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FinanceBudget budget;

    @JsonProperty("budget")
    public Map<String, Object> budgetSummary() {
        if (budget == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", budget.getId());
        map.put("name", budget.getName());
        map.put("accountNumber", budget.getAccountNumber());
        map.put("budgetType", budget.getBudgetType());
        map.put("fiscalYearId", budget.getFiscalYearId());
        map.put("costCenterId", budget.getCostCenterId());
        map.put("label", budget.getName());
        return map;
    }
}
