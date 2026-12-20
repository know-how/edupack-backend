package com.edupack.parameters.country.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@Setter
@Entity
@EqualsAndHashCode(callSuper = true)
@EntityListeners(AuditingEntityListener.class)
public class Country extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String name;

    @Column(length = 2)
    private String code;

    @Column(length = 10)
    private String dialCode;

    @Column(name = "currency_code", length = 3)
    private String currencyCode;

    @Column(length = 100)
    private String currencyName;

    @Column(length = 100)
    private String region;

    @Column(name = "default_country")
    private Boolean defaultCountry = false;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code", referencedColumnName = "code", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private SystemCurrency systemCurrency;

    @JsonProperty("currency")
    public Map<String, Object> currencySummary() {
        if (systemCurrency == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", systemCurrency.getId());
        map.put("name", systemCurrency.getName());
        map.put("code", systemCurrency.getCode());
        map.put("symbol", systemCurrency.getSymbol());
        map.put("label", systemCurrency.getName() + " (" + systemCurrency.getCode() + ")");
        return map;
    }

    public static Country fromCommand(CreateCountryCommand createDto) {
        if (createDto == null) {
            return null;
        }
        Country country = new Country();
        country.update(createDto);
        return country;
    }

    public void update(CreateCountryCommand createCountryCommand) {
        this.name = createCountryCommand.getName();
        this.code = createCountryCommand.getCode();
        this.dialCode = createCountryCommand.getDialCode();
        this.currencyCode = createCountryCommand.getCurrencyCode();
        this.currencyName = createCountryCommand.getCurrencyName();
        this.region = createCountryCommand.getRegion();
        if (createCountryCommand.getDefaultCountry() != null) {
            this.defaultCountry = createCountryCommand.getDefaultCountry();
        }
    }
}
