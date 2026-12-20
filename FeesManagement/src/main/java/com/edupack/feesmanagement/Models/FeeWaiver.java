package com.edupack.feesmanagement.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.user.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Getter
@Setter
@Table(name = "fee_waiver")
public class FeeWaiver extends BaseEntity {

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id")
    private AdmissionStudent student;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fee_structure_item_id")
    private FeeStructureItem feeStructureItem;

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal amount;

    @Column(length = 1000)
    private String reason;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(nullable = false, length = 30)
    private String status = "PENDING";

    private LocalDateTime approvedAt;

    @JsonProperty("student")
    public Map<String, Object> studentSummary() {
        if (student == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", student.getId());
        String label = ((student.getFirstname() == null ? "" : student.getFirstname()) + " "
                + (student.getLastname() == null ? "" : student.getLastname())).trim();
        map.put("label", label + (student.getStudentNumber() == null ? "" : " (" + student.getStudentNumber() + ")"));
        map.put("name", label);
        map.put("code", student.getStudentNumber());
        return map;
    }

    @JsonProperty("feeStructureItem")
    public Map<String, Object> feeStructureItemSummary() {
        if (feeStructureItem == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", feeStructureItem.getId());
        map.put("label", feeStructureItem.feeItemSummary() == null ? "Fee item #" + feeStructureItem.getId()
                : feeStructureItem.feeItemSummary().get("label"));
        map.put("amount", feeStructureItem.getAmount());
        Map<String, Object> structure = feeStructureItem.feeStructureSummary();
        if (structure != null) map.put("feeStructure", structure);
        return map;
    }

    @JsonProperty("approvedBy")
    public Map<String, Object> approvedBySummary() {
        if (approvedBy == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", approvedBy.getId());
        map.put("label", approvedBy.getUsername());
        map.put("username", approvedBy.getUsername());
        return map;
    }
}
