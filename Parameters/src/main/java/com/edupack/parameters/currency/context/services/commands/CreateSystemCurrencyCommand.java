package com.edupack.parameters.currency.context.services.commands;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class CreateSystemCurrencyCommand {

    @NotBlank(message = "Name of currency should be provided")
    private String name;

    @NotBlank(message = "Currency code should be provided")
    private String code;

    private boolean isDefaultCurrency;

}
