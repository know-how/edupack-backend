package com.edupack.financialcore.Model;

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
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Maps the V2 {@code journal_entry} table (Flyway V2__financial_foundation.sql).
 * Status per schema CHECK: DRAFT | PENDING_APPROVAL | APPROVED | POSTED | REVERSED.
 * The partial unique index {@code uk_journal_source_posted} (DB-level, V2)
 * prevents posting the same source document twice.
 */
@Entity
@Table(name = "journal_entry", uniqueConstraints = @UniqueConstraint(name = "uk_journal_entry_number", columnNames = "entry_number"))
@Data
@EqualsAndHashCode(callSuper = true)
public class JournalEntry extends BaseEntity {

    @Column(name = "entry_number", nullable = false, length = 50)
    private String entryNumber;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, length = 20)
    private String status = "DRAFT";

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "fiscal_year_id", nullable = false)
    private FiscalYear fiscalYear;

    @Column(name = "source_document_type", length = 50)
    private String sourceDocumentType;

    @Column(name = "source_document_id")
    private Long sourceDocumentId;

    @Column(name = "fiscal_period_id")
    private Long fiscalPeriodId;

    // @JsonIgnore: lazy self-reference; only populated by future reversal workflows
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reversed_by_journal_id")
    private JournalEntry reversedByJournal;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fiscal_period_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private FiscalPeriod fiscalPeriod;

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

    @JsonProperty("fiscalPeriod")
    public Map<String, Object> fiscalPeriodSummary() {
        if (fiscalPeriod == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", fiscalPeriod.getId());
        map.put("name", fiscalPeriod.getName());
        map.put("status", fiscalPeriod.getStatus());
        map.put("startDate", fiscalPeriod.getStartDate());
        map.put("endDate", fiscalPeriod.getEndDate());
        map.put("fiscalYearId", fiscalPeriod.getFiscalYearId());
        map.put("label", fiscalPeriod.getName());
        return map;
    }
}
