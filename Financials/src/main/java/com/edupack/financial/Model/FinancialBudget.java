package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.currency.context.Models.Money;
import com.edupack.parameters.enums.DocumentStatus;
import jakarta.persistence.*;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.financial.Model
 * @DATE : 06/29/2025
 */
public class FinancialBudget extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private FinancialFiscalYear fiscalYear;

    @ManyToOne(fetch = FetchType.LAZY)
    private CostCenter costCenter;

    @ManyToOne(fetch = FetchType.LAZY)
    private FinancialLedgerAccount ledgerAccount;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "budget_amount", precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "budget_currency"))
    })
    private Money budgetedAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status; // ACTIVE, CLOSED, REVISED
}
