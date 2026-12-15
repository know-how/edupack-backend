package com.edupack.financialcore.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Commitments and appropriations against a vote line. Balances are derived:
 * available = budgetAmount + credits - debits (excluding REVERSED entries).
 */
@Entity
@Table(name = "finance_vote_ledger")
@Data
@EqualsAndHashCode(callSuper = true)
public class VoteLedger extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vote_line_id", nullable = false)
    private VoteLine voteLine;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal credit = BigDecimal.ZERO;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal debit = BigDecimal.ZERO;

    @Column(length = 64)
    private String source;

    @Column(name = "external_doc", length = 120)
    private String externalDoc;

    @Column(length = 32)
    private String status = "PENDING";

    @Column(length = 500)
    private String description;

    @Column(name = "transaction_date")
    private LocalDate transactionDate;
}
