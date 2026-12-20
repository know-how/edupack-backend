package com.edupack.procurement.Model;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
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
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "procurement_budget_allocation")
@Getter
@Setter
public class ProcurementBudgetAllocation extends BaseEntity {

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "requisition_line_id")
    private Long requisitionLineId;

    @Column(name = "credit", precision = 19, scale = 4)
    private BigDecimal credit;

    @Column(name = "debit", precision = 19, scale = 4)
    private BigDecimal debit;

    @Column(name = "allocated_by", length = 120)
    private String allocatedBy;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private HumanResourceDepartment department;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requisition_line_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ProcurementRequisitionLine requisitionLine;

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

    @JsonProperty("requisitionLine")
    public Map<String, Object> requisitionLineSummary() {
        if (requisitionLine == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", requisitionLine.getId());
        map.put("itemSpecification", requisitionLine.getItemSpecification());
        map.put("status", requisitionLine.getStatus());
        map.put("label", requisitionLine.getItemSpecification());
        return map;
    }
}
