package com.edupack.parameters.currency.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.currency.context.services.commands.CreateSystemCurrencyCommand;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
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
