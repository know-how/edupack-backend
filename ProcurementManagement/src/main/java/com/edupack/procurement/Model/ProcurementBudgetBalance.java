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
@Table(name = "procurement_budget_balance")
@Getter
@Setter
public class ProcurementBudgetBalance extends BaseEntity {

    @Column(name = "department_id", nullable = false, unique = true)
    private Long departmentId;

    @Column(name = "balance", precision = 19, scale = 4)
    private BigDecimal balance;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private HumanResourceDepartment department;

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
}
