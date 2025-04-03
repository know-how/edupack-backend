package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.financial.Model
 * @Date 24/7/2023
 */
@Entity
@Getter
@Setter
public class FinancialReport extends BaseEntity {
    /* Created by knowhow on 24/7/2023 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private BigDecimal totalRevenue;

    private BigDecimal totalExpenses;

    private BigDecimal netIncome;
}
 