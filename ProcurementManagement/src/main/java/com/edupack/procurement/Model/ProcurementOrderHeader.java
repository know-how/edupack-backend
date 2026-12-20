package com.edupack.procurement.Model;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financialcore.Model.VoteLine;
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
@Table(name = "procurement_order_header")
@Getter
@Setter
public class ProcurementOrderHeader extends BaseEntity {

    @Column(name = "order_number", nullable = false, unique = true, length = 64)
    private String orderNumber;

    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "supplier_id")
    private ProcurementSupplier supplier;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "order_type", length = 64)
    private String orderType;

    @Column(name = "vote_code", length = 64)
    private String voteCode;

    @Column(name = "payment_type", length = 32)
    private String paymentType;

    @Column(name = "payment_status", length = 32)
    private String paymentStatus = "PENDING";

    @Column(name = "delivery_status", length = 32)
    private String deliveryStatus = "PENDING";

    @Column(name = "status", length = 32)
    private String status = "PENDING";

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "classification", length = 32)
    private String classification;

    @Column(name = "delivery_address", length = 500)
    private String deliveryAddress;

    @Column(name = "contract_quote", length = 64)
    private String contractQuote;

    @Column(name = "validity", length = 64)
    private String validity;

    @Column(name = "total_amount", precision = 19, scale = 4)
    private BigDecimal totalAmount;

    @Column(name = "tax_amount", precision = 19, scale = 4)
    private BigDecimal taxAmount;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private HumanResourceDepartment department;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vote_code", referencedColumnName = "vote_code", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private VoteLine voteLine;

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

    @JsonProperty("voteLine")
    public Map<String, Object> voteLineSummary() {
        if (voteLine == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", voteLine.getId());
        map.put("voteCode", voteLine.getVoteCode());
        map.put("description", voteLine.getDescription());
        map.put("label", voteLine.getVoteCode() + " - " + voteLine.getDescription());
        return map;
    }
}
