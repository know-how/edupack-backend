package com.edupack.financialcore.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * Maps the V2 {@code fiscal_year} table (Flyway V2__financial_foundation.sql).
 * Status values per schema CHECK: OPEN | CLOSED | PENDING.
 */
@Entity
@Table(name = "fiscal_year", uniqueConstraints = @UniqueConstraint(name = "uk_fiscal_year_name", columnNames = "year_name"))
@Data
@EqualsAndHashCode(callSuper = true)
public class FiscalYear extends BaseEntity {

    @Column(name = "year_name", nullable = false, length = 50)
    private String yearName;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "OPEN";
}
