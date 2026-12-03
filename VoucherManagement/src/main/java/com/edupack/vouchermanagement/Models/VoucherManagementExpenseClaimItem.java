package com.edupack.vouchermanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financial.Model.FinancialLedgerAccount;
import com.edupack.Hr.context.Models.HumanResourceSection;
import com.edupack.parameters.currency.context.Models.Money;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.vouchermanagement.Models
 * @DATE : 08/23/2025
 */
@Entity
@Table(name = "expense_claim_items")
@Getter
@Setter
public class VoucherManagementExpenseClaimItem extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_claim_id", nullable = false)
    private VoucherManagementExpenseClaim expenseClaim;

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private LocalDate expenseDate;

    @Column(nullable = false)
    private String description;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "item_amount", precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "item_currency"))
    })
    private Money itemAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gl_account_id", nullable = false)
    private FinancialLedgerAccount expenseAccount; // GL Account for this specific expense item

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_center_id")
    private HumanResourceSection costCenter; // Optional, for detailed expense allocation

}
