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

/**
 * Maps the V2 {@code chart_of_accounts} table (Flyway V2__financial_foundation.sql).
 * account_type per schema CHECK: ASSET | LIABILITY | EQUITY | REVENUE | EXPENSE.
 * normal_balance per schema CHECK: DEBIT | CREDIT.
 */
@Entity
@Table(name = "chart_of_accounts", uniqueConstraints = @UniqueConstraint(name = "uk_coa_account_number", columnNames = "account_number"))
@Data
@EqualsAndHashCode(callSuper = true)
public class ChartOfAccount extends BaseEntity {

    @Column(name = "account_number", nullable = false, length = 20)
    private String accountNumber;

    @Column(name = "account_name", nullable = false, length = 255)
    private String accountName;

    @Column(name = "account_type", nullable = false, length = 20)
    private String accountType;

    @Column(name = "normal_balance", nullable = false, length = 10)
    private String normalBalance;

    @Column(length = 500)
    private String description;

    // @JsonIgnore: self-referential hierarchy pointer; serializing it would cycle/proxy-fail
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_account_id")
    private ChartOfAccount parentAccount;
}
