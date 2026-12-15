package com.edupack.parameters.currency.context.exchange;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateCurrencyExchangeRateCommand {

    private BigDecimal rate;

    private LocalDate effectiveDate;

    private String baseCurrencyCode;

    private String notes;
}
