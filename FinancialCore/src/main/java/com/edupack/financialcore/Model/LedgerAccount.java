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

import java.math.BigDecimal;

/**
 * Maps the V2 {@code ledger_account} table (Flyway V2__financial_foundation.sql).
 * One ledger account exists per chart account per fiscal year
 * ({@code uk_ledger_account_number UNIQUE (account_number, fiscal_year_id)}).
 */
@Entity
@Table(name = "ledger_account", uniqueConstraints = @UniqueConstraint(name = "uk_ledger_account_number", columnNames = {"account_number", "fiscal_year_id"}))
@Data
@EqualsAndHashCode(callSuper = true)
public class LedgerAccount extends BaseEntity {

    @Column(name = "account_number", nullable = false, length = 20)
    private String accountNumber;

    @Column(name = "account_name", nullable = false, length = 255)
    private String accountName;

    @Column(name = "account_type", nullable = false, length = 20)
    private String accountType;

    @Column(name = "normal_balance", nullable = false, length = 10)
    private String normalBalance;

    @Column(name = "opening_balance", nullable = false, precision = 19, scale = 4)
    private BigDecimal openingBalance = BigDecimal.ZERO;

    @Column(name = "current_balance", nullable = false, precision = 19, scale = 4)
    private BigDecimal currentBalance = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "fiscal_year_id", nullable = false)
    private FiscalYear fiscalYear;

    // @JsonIgnore: hierarchy pointer only — serializing it drags in lazy COA proxies
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_account_id")
    private ChartOfAccount parentAccount;

    @Column(length = 500)
    private String description;
}
