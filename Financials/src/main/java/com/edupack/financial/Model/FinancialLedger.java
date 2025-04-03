package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.financial.Model
 * @Date 12/11/2022
 */
@Entity
@Getter
@Setter
public class FinancialLedger extends BaseEntity {
    /* Created by knowhow on 12/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String transactionType;

    private BigDecimal amount;

    @ManyToOne
    private FinancialAccount account;
}
 