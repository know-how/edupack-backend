package com.edupack.parameters.bank.context;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.country.context.Country;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@EntityListeners(AuditingEntityListener.class)
@Entity
@Table(name = "banks")
public class Bank extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    private String code;

    @Column(name = "country_code", length = 2)
    private String countryCode;

    @Column(name = "currency_id")
    private Long currencyId;

    @Column(name = "swift_code", length = 30)
    private String swiftCode;

    @Column(name = "head_office_address", length = 500)
    private String headOfficeAddress;

    @Column(name = "contact_details", length = 255)
    private String contactDetails;

    private String branch;

    @Column(name = "account_number", length = 100)
    private String accountNumber;

    @Transient
    private String currencyName;

    @Transient
    private String currencyCode;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_code", referencedColumnName = "code", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Country country;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private SystemCurrency systemCurrency;

    @JsonProperty("country")
    public Map<String, Object> countrySummary() {
        if (country == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", country.getId());
        map.put("name", country.getName());
        map.put("code", country.getCode());
        map.put("dialCode", country.getDialCode());
        map.put("label", country.getName() + " (" + country.getCode() + ")");
        return map;
    }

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

    public static Bank fromCommand(BankCommand createDto) {
        if (createDto == null) {
            return null;
        }
        Bank bank = new Bank();
        bank.update(createDto);
        return bank;
    }

    public void update(BankCommand bankCommand) {
        this.setName(bankCommand.getName());
        this.setCode(bankCommand.getCode());
        this.setCountryCode(bankCommand.getCountryCode());
        this.setCurrencyId(bankCommand.getCurrencyId());
        this.setSwiftCode(bankCommand.getSwiftCode());
        this.setHeadOfficeAddress(bankCommand.getHeadOfficeAddress());
        this.setContactDetails(bankCommand.getContactDetails());
        this.setBranch(bankCommand.getBranch());
        this.setAccountNumber(bankCommand.getAccountNumber());
    }
}
