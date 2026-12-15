package com.edupack.parameters.currency.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.currency.context.services.commands.CreateSystemCurrencyCommand;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Getter
@Setter
@EntityListeners(AuditingEntityListener.class)
public class SystemCurrency extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String code; // eg USD, USD, EUR, GBP, ZWL

    @Column
    private boolean defaultCurrency;

    @Column(length = 12)
    private String symbol;

    @Column(name = "symbol_position", length = 10)
    private String symbolPosition = "BEFORE";

    @Column(name = "decimal_precision")
    private Integer decimalPrecision = 2;

    @Column(name = "sub_unit_name", length = 40)
    private String subUnitName;

    @Column(name = "exchange_rate", precision = 19, scale = 8)
    private BigDecimal exchangeRate = BigDecimal.ONE;

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    public static SystemCurrency fromCommand(CreateSystemCurrencyCommand createCurrencyCommand) {

        if (createCurrencyCommand == null) {
            return null;
        }
        SystemCurrency systemCurrency = new SystemCurrency();
        systemCurrency.update(createCurrencyCommand);
        return systemCurrency;
    }

    public void update(CreateSystemCurrencyCommand createCurrencyCommand) {

        this.setName(createCurrencyCommand.getName());
        this.setCode(createCurrencyCommand.getCode());
        this.setDefaultCurrency(createCurrencyCommand.isDefaultCurrency());
        this.setSymbol(createCurrencyCommand.getSymbol());
        this.setSymbolPosition(createCurrencyCommand.getSymbolPosition());
        this.setDecimalPrecision(createCurrencyCommand.getDecimalPrecision());
        this.setSubUnitName(createCurrencyCommand.getSubUnitName());
        this.setExchangeRate(createCurrencyCommand.getExchangeRate());
        this.setEffectiveDate(createCurrencyCommand.getEffectiveDate());
//        this.setActive(createCurrencyCommand.isActive());

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SystemCurrency)) return false;
        SystemCurrency systemCurrency = (SystemCurrency) o;
        return getName().equals(systemCurrency.getName()) &&
                getCode().equals(systemCurrency.getCode());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getCode());
    }
}
