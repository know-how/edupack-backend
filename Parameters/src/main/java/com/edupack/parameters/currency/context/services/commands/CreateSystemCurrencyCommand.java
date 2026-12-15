package com.edupack.parameters.currency.context.services.commands;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateSystemCurrencyCommand {

    @NotBlank(message = "Name of currency should be provided")
    private String name;

    @NotBlank(message = "Currency code should be provided")
    private String code;

    private boolean isDefaultCurrency;

    private String symbol;

    private String symbolPosition = "BEFORE";

    private Integer decimalPrecision = 2;

    private String subUnitName;

    /** Rate relative to the base currency when this currency is created. */
    private BigDecimal exchangeRate = BigDecimal.ONE;

    /** Date from which the initial exchange rate applies. */
    private LocalDate effectiveDate;

}
