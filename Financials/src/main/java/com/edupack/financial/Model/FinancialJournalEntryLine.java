package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.currency.context.Models.Money;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.financial.Model
 * @DATE : 06/29/2025
 */
@Entity
@Getter
@Setter
public class FinancialJournalEntryLine extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", nullable = false)
    private FinancialJournalEntry journalEntry;

    @ManyToOne(fetch = FetchType.LAZY)
    private FinancialLedgerAccount ledgerAccount;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "debit_amount", precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "debit_currency"))
    })
    private Money debit;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "credit_amount", precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "credit_currency"))
    })
    private Money credit;

    private String narration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_center_id")
    private CostCenter costCenter; // Optional, for departmental accounting

    @Column(nullable = false)
    private Integer lineNumber;
}
