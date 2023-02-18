package com.edupack.parameters.currency.context;

import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Getter
@Setter
@EntityListeners(AuditingEntityListener.class)
public class Currency extends BaseEntity {

    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, unique = true)
    private String code;

    @Column
    private boolean defaultCurrency;

    @Column(nullable = false)
    private double rateToDefault;

    private boolean active;

    public static Currency fromCommand(CreateCurrencyCommand createCurrencyCommand) {

        if (createCurrencyCommand == null) {
            return null;
        }
        Currency currency = new Currency();
        currency.setName(createCurrencyCommand.getName());
        currency.setDescription(createCurrencyCommand.getDescription());
        currency.setCode(createCurrencyCommand.getCode());
        currency.setRateToDefault(createCurrencyCommand.getRateToDefault());
        currency.setDefaultCurrency(createCurrencyCommand.isDefaultCurrency());
        currency.setActive(createCurrencyCommand.isActive());

        return currency;
    }

    public void update(CreateCurrencyCommand createCurrencyCommand) {

        if (createCurrencyCommand == null) {
            return;
        }
        this.setName(createCurrencyCommand.getName());
        this.setDescription(createCurrencyCommand.getDescription());
        this.setCode(createCurrencyCommand.getCode());
        this.setRateToDefault(createCurrencyCommand.getRateToDefault());
        this.setDefaultCurrency(createCurrencyCommand.isDefaultCurrency());
        this.setActive(createCurrencyCommand.isActive());

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Currency)) return false;
        Currency currency = (Currency) o;
        return getName().equals(currency.getName()) &&
                getCode().equals(currency.getCode());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getCode());
    }
}
