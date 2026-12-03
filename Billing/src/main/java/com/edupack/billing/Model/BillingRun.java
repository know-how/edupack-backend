package com.edupack.billing.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.HashMap;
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
}
