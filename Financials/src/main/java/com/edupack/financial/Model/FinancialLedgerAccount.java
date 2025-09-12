package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.financial.Model
 * @Date 12/11/2022
 */
@Entity
@Getter
@Setter
public class FinancialLedgerAccount extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String accountNumber; // e.g., 1000 (Assets), 2000 (Liabilities), 4000 (Revenue), 5000 (Expenses)

    @Column(nullable = false)
    private String accountName;

    @Column(nullable = false)
    private String accountType; // e.g., Asset, Liability, Equity, Revenue, Expense

    private String description;

    @Column(nullable = false)
    private boolean active;
}
 