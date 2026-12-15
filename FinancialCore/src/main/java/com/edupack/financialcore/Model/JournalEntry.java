package com.edupack.financialcore.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
}
