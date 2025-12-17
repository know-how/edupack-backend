package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financial.services.command.CreateFinancialCurrency;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.financial.Model
 * @Date 24/7/2023
 */
@Entity
@Getter
@Setter
public class FinancialExchangeRate extends BaseEntity {
    /* Created by knowhow on 24/7/2023 */

    @OneToOne()
    private FinancialCurrency sourceCurrency;

    @OneToOne()
    private FinancialCurrency finalCurrency;

    private Double rate; // converted to USD

    public static FinancialCurrency fromCommand(CreateFinancialCurrency createFinancialCurrency) {
        if (createFinancialCurrency == null) {
            return null;
        }

        FinancialCurrency financialCurrency = new FinancialCurrency();
        financialCurrency.update(createFinancialCurrency);
        return financialCurrency;
    }

    public void update(CreateFinancialCurrency createFinancialCurrency) {
        this.setRate(createFinancialCurrency.getRate());
    }
}
