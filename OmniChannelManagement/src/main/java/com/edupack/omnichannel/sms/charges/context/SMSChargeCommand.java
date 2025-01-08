package com.edupack.omnichannel.sms.charges.context;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.edupack.parameters.currency.context.Currency;
import com.edupack.parameters.currency.context.CurrencyDeserializer;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Data
public class SMSChargeCommand {

    @JsonIgnore
    private long id;

    @JsonProperty("currencyCode")
    @JsonDeserialize(using = CurrencyDeserializer.class)
    @NotNull(message = "Currency should be provided")
    private Currency currency;

    private double amount;

}
