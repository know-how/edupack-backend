package com.edupack.financialcore.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Entity
@Table(name = "finance_budget")
@Data
@EqualsAndHashCode(callSuper = true)
public class FinanceBudget extends BaseEntity {

    @Column(name = "fiscal_year_id", nullable = false)
    private Long fiscalYearId;

    @Column(name = "cost_center_id")
    private Long costCenterId;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "account_number", length = 20)
    private String accountNumber;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(name = "budget_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal budgetAmount = BigDecimal.ZERO;

    @Column(name = "consumed_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal consumedAmount = BigDecimal.ZERO;

    @Column(length = 8)
    private String currency = "USD";

    @Column(length = 32)
    private String status = "ACTIVE";

    @Column(name = "budget_type", length = 32)
    private String budgetType = "GENERAL";
}
