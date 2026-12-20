package com.edupack.feesmanagement.Models;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.usermanager.user.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Getter
@Setter
@Table(name = "fee_student_discount", uniqueConstraints = @UniqueConstraint(name = "uk_fee_student_discount",
        columnNames = {"student_id", "discount_id", "academic_year_id"}))
public class StudentDiscount extends BaseEntity {

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id")
    private AdmissionStudent student;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "discount_id")
    private Discount discount;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id")
    private AdmissionAcademicYear academicYear;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(nullable = false, length = 30)
    private String status = "PENDING";

    @Column(length = 1000)
    private String reason;

    private LocalDateTime appliedAt = LocalDateTime.now();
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

    @JsonProperty("discount")
    public Map<String, Object> discountSummary() {
        if (discount == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", discount.getId());
        map.put("code", discount.getCode());
        map.put("name", discount.getName());
        map.put("label", discount.getName() + " (" + discount.getCode() + ")");
        map.put("type", discount.getDiscountType());
        map.put("value", discount.getValue());
        return map;
    }

    @JsonProperty("academicYear")
    public Map<String, Object> academicYearSummary() {
        if (academicYear == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", academicYear.getId());
        String label = academicYear.getYear() == null ? null : String.valueOf(academicYear.getYear().getYear());
        map.put("name", label);
        map.put("label", label);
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
