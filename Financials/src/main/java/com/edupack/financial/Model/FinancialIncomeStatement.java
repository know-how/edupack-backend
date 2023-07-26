package com.edupack.financial.Model;

import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.financial.Model
 * @Date 24/7/2023
 */
@Entity
@Getter
@Setter
public class FinancialIncomeStatement extends BaseEntity {
    /* Created by knowhow on 24/7/2023 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal totalRevenue;

    private BigDecimal totalExpenses;
}
 