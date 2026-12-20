package com.edupack.billing.Model;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financialcore.Model.FiscalYear;
import com.edupack.usermanager.user.model.User;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Maps the V3 {@code billing_run} table (Flyway V3__student_billing.sql).
 * A batch of invoices generated for a fee structure / period.
 * run_type per schema CHECK: TUITION | HOSTEL | REGISTRATION | GRADUATION |
 * LIBRARY | MANUAL | ALL. Status per schema CHECK: DRAFT | RUNNING | COMPLETED |
 * PARTIAL | FAILED | REVERSED.
 */
@Entity
@Table(name = "billing_run", uniqueConstraints = @UniqueConstraint(name = "uk_billing_run_number", columnNames = "run_number"))
@Data
@EqualsAndHashCode(callSuper = true)
public class BillingRun extends BaseEntity {

    @Column(name = "run_number", nullable = false, length = 50)
    private String runNumber;

    @Column(name = "run_name", nullable = false, length = 255)
    private String runName;

    @Column(name = "run_type", nullable = false, length = 30)
    private String runType;

    @Column(nullable = false, length = 20)
    private String status = "DRAFT";

    /** FK -> fiscal_year.id (FinancialCore table, kept as plain id). */
    @Column(name = "fiscal_year_id", nullable = false)
    private Long fiscalYearId;

    /** FK -> admission_academic_year.id (cross-module, kept as plain id). */
    @Column(name = "academic_year_id")
    private Long academicYearId;

    /** FK -> admission_program.id (cross-module, kept as plain id). */
    @Column(name = "program_id")
    private Long programId;

    @Column(name = "run_date", nullable = false)
    private LocalDate runDate;

    /** FK -> users.id (cross-module, kept as plain id). */
    @Column(name = "operator_id")
    private Long operatorId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "parameters_json")
    private Map<String, Object> parametersJson = new HashMap<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "summary_json")
    private Map<String, Object> summaryJson = new HashMap<>();

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fiscal_year_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FiscalYear fiscalYear;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private AdmissionAcademicYear academicYear;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private AdmissionProgram program;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operator_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User operator;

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

    @JsonProperty("program")
    public Map<String, Object> programSummary() {
        if (program == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", program.getId());
        if (program.getProgram() != null) {
            map.put("curriculumProgramId", program.getProgram().getId());
            map.put("name", program.getProgram().getName());
            map.put("code", program.getProgram().getCode());
            map.put("label", program.getProgram().getName() + " (" + program.getProgram().getCode() + ")");
        } else {
            map.put("label", "Admission programme #" + program.getId());
        }
        return map;
    }

    @JsonProperty("operator")
    public Map<String, Object> operatorSummary() {
        if (operator == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", operator.getId());
        map.put("username", operator.getUsername());
        map.put("label", operator.getUsername());
        return map;
    }
}
