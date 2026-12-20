package com.edupack.procurement.Model;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financialcore.Model.FinanceBudget;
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

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "procurement_requisition_header")
@Getter
@Setter
public class ProcurementRequisitionHeader extends BaseEntity {

    @Column(name = "requisition_date", nullable = false)
    private LocalDate requisitionDate;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "requester", length = 120)
    private String requester;

    @Column(name = "status", length = 32)
    private String status = "PENDING";

    @Column(name = "notes", length = 500)
    private String notes;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stage_id")
    private ProcurementRequisitionStage stage;

    @Column(name = "budget_id")
    private Long budgetId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private HumanResourceDepartment department;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FinanceBudget budget;

    @JsonProperty("department")
    public Map<String, Object> departmentSummary() {
        if (department == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", department.getId());
        map.put("name", department.getName());
        map.put("code", department.getCode());
        map.put("label", department.getName() + (department.getCode() == null ? "" : " (" + department.getCode() + ")"));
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
        map.put("fiscalYearId", budget.getFiscalYearId());
        map.put("label", budget.getName());
        return map;
    }
}
