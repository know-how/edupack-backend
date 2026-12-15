package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "procurement_budget_balance")
@Getter
@Setter
public class ProcurementBudgetBalance extends BaseEntity {

    @Column(name = "department_id", nullable = false, unique = true)
    private Long departmentId;

    @Column(name = "balance", precision = 19, scale = 4)
    private BigDecimal balance;
}
