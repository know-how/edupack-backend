package com.edupack.parameters.country.context;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class CreateCountryCommand {

    @NotBlank(message = "Country name should be provided")
    private String name;

    @NotBlank(message = "Country ISO code should be provided")
    private String code;

    private String dialCode;
    private String currencyCode;
    private String currencyName;
    private String region;
    private Boolean defaultCountry;
}
