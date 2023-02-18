package com.edupack.parameters.currency.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Wilson Chiviti
 * @created 18/06/2020 - 18:08
 * @project payments-commons
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CurrencyConversion {

    private String fromCurrencyCode;

    private double fromAmount;

    private String toCurrencyCode;

    private double conversionResultAmount;

}
