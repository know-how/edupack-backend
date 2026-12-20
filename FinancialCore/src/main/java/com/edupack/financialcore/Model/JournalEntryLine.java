package com.edupack.financialcore.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.campus.Models.Campus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Maps the V2 {@code journal_entry_line} table (Flyway V2__financial_foundation.sql).
 * Schema enforces one leg per line ({@code ck_jel_one_leg}) and non-negative
 * amounts ({@code ck_jel_amounts_non_negative}).
 */
@Entity
@Table(name = "journal_entry_line")
@Data
@EqualsAndHashCode(callSuper = true)
public class JournalEntryLine extends BaseEntity {

    // EAGER: no OneToMany back-reference exists on JournalEntry, so serialization
    // cannot cycle; LAZY would otherwise leak the ByteBuddyInterceptor proxy to Jackson.
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "journal_entry_id", nullable = false)
    private JournalEntry journalEntry;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ledger_account_id", nullable = false)
    private LedgerAccount ledgerAccount;

    // EAGER: small scalar-only reference entity (see note on journalEntry)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cost_center_id")
    private CostCenter costCenter;

    @Column(name = "line_number", nullable = false)
    private Integer lineNumber;

    @Column(name = "debit_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal debitAmount = BigDecimal.ZERO;

    @Column(name = "credit_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal creditAmount = BigDecimal.ZERO;

    @Column(length = 500)
    private String narration;

    @Column(name = "campus_id")
    private Long campusId;

    @Column(length = 8)
    private String currency;

    @Column(name = "fx_rate", precision = 19, scale = 8)
    private BigDecimal fxRate = BigDecimal.ONE;

    @Column(name = "base_debit", precision = 19, scale = 4)
    private BigDecimal baseDebit = BigDecimal.ZERO;

    @Column(name = "base_credit", precision = 19, scale = 4)
    private BigDecimal baseCredit = BigDecimal.ZERO;

    @Column(name = "exchange_rate_version_id")
    private Long exchangeRateVersionId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campus_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Campus campus;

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
}
