package com.edupack.parameters.currency.context.Models;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.currency.context.Models
 * @DATE : 06/29/2025
 */
@Embeddable
@Getter
@Setter
public class Money {
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @OneToOne
    private SystemCurrency systemCurrency;

}