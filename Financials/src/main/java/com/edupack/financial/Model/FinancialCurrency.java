package com.edupack.financial.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financial.services.command.CreateFinancialCurrency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class FinancialCurrency extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String title;

    public static FinancialCurrency fromCommand(CreateFinancialCurrency command) {
        if (command == null)
            return null;
        FinancialCurrency currency = new FinancialCurrency();
        currency.update(command);
        return currency;
    }

    public void update(CreateFinancialCurrency command) {
        this.code = command.getCode();
        this.title = command.getTitle();
    }
}
