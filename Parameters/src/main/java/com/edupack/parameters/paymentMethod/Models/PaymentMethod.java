package com.edupack.parameters.paymentMethod.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.bank.context.Bank;
import com.edupack.parameters.country.context.Country;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.edupack.parameters.paymentMethod.services.commands.CreatePaymentMethod;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import lombok.val;

import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Setter
@Getter
public class PaymentMethod extends BaseEntity {

    private String name;
    private String description;

    @ManyToOne(cascade = CascadeType.ALL)
    private SystemCurrency systemCurrency;

    private String type = "OFFLINE";
    private String ledgerCode;
    private boolean requiresReference;
    private boolean requiresUpload;
    private String transactionFeeType = "NONE";
    private java.math.BigDecimal transactionFeeValue = java.math.BigDecimal.ZERO;

    @Column(name = "country_code", length = 2)
    private String countryCode;

    @Column(name = "bank_id")
    private Long bankId;

    @jakarta.persistence.Transient
    private String bankName;

    @jakarta.persistence.Transient
    private String bankCode;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Bank bank;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_code", referencedColumnName = "code", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Country country;

    @JsonProperty("bank")
    public Map<String, Object> bankSummary() {
        if (bank == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", bank.getId());
        map.put("name", bank.getName());
        map.put("code", bank.getCode());
        map.put("label", bank.getName() + (bank.getCode() == null ? "" : " (" + bank.getCode() + ")"));
        return map;
    }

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

    public static PaymentMethod fromCommand(CreatePaymentMethod createPaymentMethod) {
        if (createPaymentMethod == null) return null;
        val paymentMethod = new PaymentMethod();
        paymentMethod.update(createPaymentMethod);
        return paymentMethod;
    }

    public void update(CreatePaymentMethod createPaymentMethod) {
        this.setName(createPaymentMethod.getName());
        this.setDescription(createPaymentMethod.getDescription());
        this.setType(createPaymentMethod.getType() == null ? "OFFLINE" : createPaymentMethod.getType());
        this.setLedgerCode(createPaymentMethod.getLedgerCode());
        this.setRequiresReference(createPaymentMethod.isRequiresReference());
        this.setRequiresUpload(createPaymentMethod.isRequiresUpload());
        this.setTransactionFeeType(createPaymentMethod.getTransactionFeeType() == null ? "NONE" : createPaymentMethod.getTransactionFeeType());
        this.setTransactionFeeValue(createPaymentMethod.getTransactionFeeValue() == null ? java.math.BigDecimal.ZERO : createPaymentMethod.getTransactionFeeValue());
        this.setCountryCode(createPaymentMethod.getCountryCode());
        this.setBankId(createPaymentMethod.getBankId());
    }
}
