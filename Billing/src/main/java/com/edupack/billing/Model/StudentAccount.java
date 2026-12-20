package com.edupack.billing.Model;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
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
 * Maps the V3 {@code student_account} table (Flyway V3__student_billing.sql).
 * The student subledger header — one active account per student
 * ({@code uk_student_account_student UNIQUE (student_id)}).
 * Status per schema CHECK: ACTIVE | FROZEN | CLOSED.
 */
@Entity
@Table(name = "student_account", uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_account_number", columnNames = "account_number"),
        @UniqueConstraint(name = "uk_student_account_student", columnNames = "student_id")
})
@Data
@EqualsAndHashCode(callSuper = true)
public class StudentAccount extends BaseEntity {

    @Column(name = "account_number", nullable = false, length = 50)
    private String accountNumber;

    /** FK -> admission_student.id (cross-module, kept as plain id). */
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    /** FK -> campus.id (cross-module, kept as plain id). */
    @Column(name = "campus_id")
    private Long campusId;

    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(name = "credit_limit", precision = 19, scale = 4)
    private BigDecimal creditLimit;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private AdmissionStudent student;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campus_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Campus campus;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency", referencedColumnName = "code", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private SystemCurrency systemCurrency;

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
        map.put("studentNumber", student.getStudentNumber());
        map.put("email", student.getEmail());
        map.put("applicationStatus", student.getApplicationStatus());
        return map;
    }

    @JsonProperty("campus")
    public Map<String, Object> campusSummary() {
        if (campus == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", campus.getId());
        map.put("name", campus.getName());
        map.put("code", campus.getCode());
        map.put("label", campus.getName() + (campus.getCode() == null ? "" : " (" + campus.getCode() + ")"));
        return map;
    }

    @JsonProperty("currencyInfo")
    public Map<String, Object> currencySummary() {
        if (systemCurrency == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", systemCurrency.getId());
        map.put("code", systemCurrency.getCode());
        map.put("name", systemCurrency.getName());
        map.put("symbol", systemCurrency.getSymbol());
        map.put("label", systemCurrency.getName() + " (" + systemCurrency.getCode() + ")");
        return map;
    }
}
