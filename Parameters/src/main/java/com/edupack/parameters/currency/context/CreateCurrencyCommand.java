package com.edupack.parameters.currency.context;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class CreateCurrencyCommand {

    @NotBlank(message = "Name of currency should be provided")
    private String name;

    @NotBlank(message = "Description of currency should be provided")
    private String description;

    @NotBlank(message = "Currency code should be provided")
    private String code;

    private boolean isDefaultCurrency;

    @NotNull(message = "Rate of this currency to the system default should be specified")
    private double rateToDefault;

    private boolean active;

}
